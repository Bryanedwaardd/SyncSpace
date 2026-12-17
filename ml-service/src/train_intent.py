"""Latih intent classifier 4 kelas: pengeluaran / pemasukan / jadwal / todo.

Input model = teks yang SUDAH di-mask (ekspresi waktu -> 'tokwaktu'/'tokdate').
Jalankan dari folder src:  python train_intent.py
"""
import random
import re
from pathlib import Path

import joblib
import pandas as pd
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import classification_report, confusion_matrix
from sklearn.pipeline import Pipeline

try:
    from .schedule_data import (HARD_JADWAL, HARD_UANG, TEST_JADWAL,
                                TEST_NON_JADWAL, make_jadwal_train)
    from .time_parser import mask_time
    from .todo_data import TEST_NON_TODO, TEST_NON_TODO_LABEL, TEST_TODO, make_todo_train
    from .todo_extra import TEST_V2, TRAIN_TODO_EXTRA
except ImportError:
    from schedule_data import (HARD_JADWAL, HARD_UANG, TEST_JADWAL,
                               TEST_NON_JADWAL, make_jadwal_train)
    from time_parser import mask_time
    from todo_data import TEST_NON_TODO, TEST_NON_TODO_LABEL, TEST_TODO, make_todo_train
    from todo_extra import TEST_V2, TRAIN_TODO_EXTRA

BASE = Path(__file__).resolve().parent.parent
MODEL_DIR = BASE / "models"

USE_EXTRA = True   # False = tanpa data tambahan (angka "sebelum" untuk tabel eksperimen)


def intent_text(text: str) -> str:
    """mask waktu -> hapus angka/nominal -> huruf saja."""
    t = mask_time(text)
    t = re.sub(r"rp\.?", " ", t)
    t = re.sub(r"\d+([.,]\d+)*\s*(ribu|rb|juta|jt|miliar|k)?\b", " tokuang ", t)
    t = re.sub(r"[^a-z\s&]", " ", t)
    return re.sub(r"\s+", " ", t).strip()


def build_train_df(seed: int = 42) -> pd.DataFrame:
    rng = random.Random(seed)
    tx = pd.read_csv(BASE / "data" / "transactions.csv")[["text", "type"]]
    tx = tx.rename(columns={"type": "intent"})
    rows = tx.to_dict("records")
    # hard negative: transaksi yang menyebut tanggal/jam. Tanpa ini model belajar
    # jalan pintas "ada tokwaktu => jadwal".
    aug = []
    for r in rows:
        if rng.random() < 0.5:
            pre = rng.choice(["tanggal 5 ", "tgl 25 ", "tadi jam 7 malam ", "kemarin ",
                              "tanggal 1 ", "hari senin ", "tadi pagi jam 8 ", "jam 2 siang ",
                              "tadi subuh ", "kemarin magrib ", "tadi asar "])
            aug.append({"text": pre + r["text"], "intent": r["intent"]})
    jad = [{"text": s, "intent": "jadwal"} for s in make_jadwal_train()]

    # to-do: buang kalimat yang juga ada di data uji (cegah kebocoran)
    held_out = set(TEST_JADWAL + TEST_NON_JADWAL + HARD_JADWAL + HARD_UANG
                   + TEST_TODO + TEST_NON_TODO + [s for s, _ in TEST_V2])
    todo = [{"text": s, "intent": "todo"} for s in make_todo_train() if s not in held_out]
    if USE_EXTRA:
        todo += [{"text": s, "intent": "todo"} for s in TRAIN_TODO_EXTRA]
    return pd.DataFrame(rows + aug + jad + todo)


def pipe() -> Pipeline:
    return Pipeline([
        ("tfidf", TfidfVectorizer(ngram_range=(1, 2), sublinear_tf=True)),
        ("clf", LogisticRegression(max_iter=1000, C=10, class_weight="balanced")),
    ])


def rule_baseline(text: str) -> str:
    """Baseline: ada ekspresi waktu DAN tidak ada nominal uang -> jadwal.
    (Tidak mengenal to-do: aturan sederhana ini tidak punya konsep 'deadline'.)"""
    m = mask_time(text)
    has_time = "tokwaktu" in m or "tokdate" in m
    has_money = bool(re.search(r"\d+\s*(ribu|rb|juta|jt|k)\b|rp\.?\s*\d", text.lower())) \
        or bool(re.search(r"\b\d{4,}\b", text))
    return "jadwal" if has_time and not has_money else "uang"


def to_group(label: str) -> str:
    """pengeluaran & pemasukan digabung jadi 'uang'; jadwal/todo tetap."""
    return label if label in ("jadwal", "todo") else "uang"


def report(name, X, y, pred, labels):
    print(f"== {name} ==")
    print(classification_report(y, pred, labels=labels, zero_division=0))
    print(confusion_matrix(y, pred, labels=labels), "(urut:", labels, ")")
    print("salah:", *[(s, a, "->", b) for s, a, b in zip(X, y, pred) if a != b], sep="\n  ")
    print()


def main():
    df = build_train_df()
    print(df["intent"].value_counts(), "\n")
    model = pipe().fit(df["text"].map(intent_text), df["intent"])

    def predict(xs):
        return [to_group(p) for p in model.predict([intent_text(s) for s in xs])]

    # A) set lama (jadwal vs uang): untuk membandingkan SEBELUM vs SESUDAH ada kelas todo
    X1 = TEST_JADWAL + TEST_NON_JADWAL
    y1 = ["jadwal"] * len(TEST_JADWAL) + ["uang"] * len(TEST_NON_JADWAL)
    report("MODEL 4 kelas, set lama", X1, y1, predict(X1), ["jadwal", "uang"])
    report("BASELINE aturan, set lama", X1, y1, [rule_baseline(s) for s in X1], ["jadwal", "uang"])

    # B) set penuh 3 kelompok (jadwal/todo/uang); hapus kalimat ganda antar daftar
    pairs = (list(zip(TEST_TODO, ["todo"] * len(TEST_TODO)))
             + list(zip(TEST_NON_TODO, TEST_NON_TODO_LABEL))
             + list(zip(TEST_JADWAL, ["jadwal"] * len(TEST_JADWAL)))
             + list(zip(TEST_NON_JADWAL, ["uang"] * len(TEST_NON_JADWAL))))
    uniq = list(dict.fromkeys(pairs))
    X2, y2 = [p[0] for p in uniq], [p[1] for p in uniq]
    report("MODEL 4 kelas, set penuh (3 kelompok)", X2, y2, predict(X2), ["jadwal", "todo", "uang"])

    # B2) test baru V2 (36 kalimat; ditulis terpisah dari data latih)
    X3, y3 = [s for s, _ in TEST_V2], [l for _, l in TEST_V2]
    report("MODEL 4 kelas, TEST_V2", X3, y3, predict(X3), ["jadwal", "todo", "uang"])

    # C) kasus sulit
    print("== KASUS SULIT ==")
    ok = 0
    hard = [(s, "jadwal") for s in HARD_JADWAL] + [(s, "uang") for s in HARD_UANG]
    for s, gold in hard:
        px = model.predict_proba([intent_text(s)])[0]
        lab = to_group(model.classes_[px.argmax()])
        ok += lab == gold
        print(f"  {'OK ' if lab == gold else 'XX '} gold={gold:6} pred={lab:6} conf={px.max():.2f}  {s!r}")
    print(f"  benar {ok}/{len(hard)}\n")

    MODEL_DIR.mkdir(exist_ok=True)
    joblib.dump(model, MODEL_DIR / "intent_model.joblib")


if __name__ == "__main__":
    main()
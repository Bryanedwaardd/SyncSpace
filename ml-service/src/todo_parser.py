"""Parser to-do: teks -> draf to-do sesuai kontrak JSON (6 field).

Memakai ulang parse_time / parse_date dari time_parser. Beda dengan jadwal:
tanggal & jam BOLEH kosong (to-do tanpa deadline itu valid), jadi tidak ada
field 'missing'. Jam am/pm ditebak tetap diputuskan aturan lama; user mengedit
di form sebelum menyimpan.
"""
import re
from datetime import date

try:
    from .amount_parser import normalize_spoken_numbers
    from .time_parser import _FILLER, parse_date, parse_time
except ImportError:
    from amount_parser import normalize_spoken_numbers
    from time_parser import _FILLER, parse_date, parse_time

# kata penanda deadline/prioritas: sinyal untuk classifier, bukan bagian judul
_TODO_FILLER = _FILLER | {"deadline", "paling", "lambat", "sebelum", "batas", "akhir",
                          "harus", "mesti", "perlu", "inget", "jangan", "lupa", "todo",
                          "penting", "urgent", "tolong", "hari", "jam", "pukul", "pkl"}


def parse_todo(text: str, today: date | None = None) -> dict:
    today = today or date.today()
    t = normalize_spoken_numbers(text)

    start = None
    tm = parse_time(t)
    t_no_time = t
    if tm:
        start, _end, _assumed, (a, b) = tm
        t_no_time = t[:a] + " " * (b - a) + t[b:]

    ev_date = None
    rest = t_no_time
    dt = parse_date(t_no_time, today)
    if dt:
        ev_date, _guessed, (a, b) = dt
        rest = rest[:a] + " " * (b - a) + rest[b:]

    words = re.findall(r"[a-z0-9&']+", rest)
    while words and words[0] in _TODO_FILLER:
        words.pop(0)
    while words and words[-1] in _TODO_FILLER:
        words.pop()
    # pulihkan huruf besar asli ("ml" -> "ML"): normalisasi tadi me-lowercase
    orig = {w.lower(): w for w in re.findall(r"[A-Za-z0-9&']+", text)}
    title = " ".join(orig.get(w, w) for w in words if w not in {"jam", "pukul"}).strip()
    title = (title[:1].upper() + title[1:]) if title else None

    return {
        "title": title,
        "due_date": ev_date.isoformat() if ev_date else None,
        "due_time": start,
    }


if __name__ == "__main__":
    import json
    ref = date(2026, 12, 1)   # Selasa
    for s in ["kumpul tugas ML besok jam 5 sore", "beli buku statistik",
              "deadline laporan jarkom tanggal 12", "jangan lupa print makalah lusa",
              "submit proposal sebelum jumat jam 12 siang"]:
        print(s, "\n  ", json.dumps(parse_todo(s, ref), ensure_ascii=False))

import sys, types, json, io
sys.path.insert(0, "src")

# fake speech & ocr (Whisper/EasyOCR asli tidak ada di sandbox)
sys.modules["speech"] = types.SimpleNamespace(transcribe=lambda p: "bayar listrik dua puluh lima ribu")
RECEIPT = """INDOMARET
Jl. Merdeka No. 10
Aqua 600ml        4.000
Indomie Goreng    3.500
Chitato           9.500
Subtotal         17.000
Total            17.000
Tunai            20.000
Kembali           3.000"""
sys.modules["ocr"] = types.SimpleNamespace(read_image=lambda p: RECEIPT)

from fastapi.testclient import TestClient
import api
c = TestClient(api.app)

KEYS = {"intent","category","amount","extracted_text","needs_confirmation","event"}
def show(label, r):
    j = r.json()
    print(f"[{r.status_code}] {label}\n   ", json.dumps(j, ensure_ascii=False))
    return j

print("== TEKS ==")
for s in ["Beli kopi 25rb", "gajian bulan ini 5 juta", "tanggal 25 bayar listrik 150rb",
          "besok jam 7 malam kerja kelompok ML", "ada rapat himpunan", "bayar kos", "jual hp lama 1 juta",
          "kumpul tugas ML besok jam 5 sore", "beli buku statistik"]:
    j = show(s, c.post("/api/v1/parse/text", json={"text": s}))
    assert set(j) == KEYS, set(j) ^ KEYS

print("\n== TODO (kontrak, tanpa model) ==")
import contract
fake = {"raw_text": "kumpul tugas ML besok jam 5 sore", "type": "todo",
        "type_confidence": 0.91, "title": "Kumpul tugas ML",
        "due_date": "2026-12-02", "due_time": "17:00"}
j = contract.from_assistant(fake, fake["raw_text"])
print("   ", json.dumps(j, ensure_ascii=False))
assert set(j) == KEYS
assert j["intent"] == "TODO" and j["needs_confirmation"] is False
assert j["event"]["title"] == "Kumpul tugas ML"
assert j["event"]["date"] == "2026-12-02" and j["event"]["start_time"] == "17:00"

no_dl = {"type": "todo", "title": "Beli buku statistik", "due_date": None, "due_time": None}
j = contract.from_assistant(no_dl, "beli buku statistik")
assert set(j) == KEYS and j["event"]["date"] is None and j["event"]["start_time"] is None

try:
    contract.from_assistant({"type": "xyz"}, "x")
    raise SystemExit("seharusnya error untuk tipe tak dikenal")
except contract.UnknownIntentError:
    print("    tipe tak dikenal -> error (bukan EXPENSE): OK")

print("\n== SUARA (transkrip palsu) ==")
j = show("voice", c.post("/api/v1/parse/voice", files={"file": ("a.wav", io.BytesIO(b"x"), "audio/wav")}))
assert set(j) == KEYS

print("\n== GAMBAR STRUK (OCR palsu) ==")
j = show("image", c.post("/api/v1/parse/image", files={"file": ("s.jpg", io.BytesIO(b"x"), "image/jpeg")}))
assert set(j) == KEYS

print("\n== KASUS ERROR ==")
sys.modules["speech"].transcribe = lambda p: ""
r = c.post("/api/v1/parse/voice", files={"file": ("a.wav", io.BytesIO(b"x"), "audio/wav")})
print(r.status_code, r.json())
sys.modules["ocr"].read_image = lambda p: "   "
r = c.post("/api/v1/parse/image", files={"file": ("s.jpg", io.BytesIO(b"x"), "image/jpeg")})
print(r.status_code, r.json())
print("\nhealth:", c.get("/health").json())
print("\nOLD endpoint /parse-any ->", c.post("/parse-any", json={"text":"x"}).status_code)
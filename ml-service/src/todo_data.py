"""Data intent 'todo' + data uji tulisan tangan.

TRAIN dibangkitkan dari template (sintetis) -> variasi terbatas.
TEST ditulis tangan & TIDAK dipakai melatih, supaya skor tidak menipu.
"""
import random

TASKS = [
    "kerjain laporan praktikum", 
    "submit tugas jarkom", "belajar buat ujian algoritma", "bikin slide presentasi",
    "revisi proposal skripsi", "fotokopi materi kuliah",
    "upload laporan ke elearning", "cari referensi jurnal", "daftar seminar karir",
    "isi KRS", "ambil titipan di fotokopian", "setor revisi ke dosen pembimbing",
    "ngerjain quiz statistika", "baca bab 3 buku database", "bersihin kamar kos",
    "perpanjang kartu perpustakaan", "kirim tugas kelompok", "review catatan kuliah",
]
VERB_LEAD = ["", "", "jangan lupa ", "harus ", "tolong catat: ", "todo: ", "mesti ", "inget ", "perlu "]
DEADLINE = ["deadline", "paling lambat", "sebelum", "batas akhir", ""]
DATES = ["besok", "lusa", "hari ini", "tanggal 8", "tgl 25", "hari jumat", "kamis depan",
         "tanggal 20 desember", "minggu depan hari senin", "tanggal 30 november"]
TIMES = ["jam 5 sore", "jam 10 pagi", "pukul 23.59", "jam 8 malam", "jam 12 siang", "jam 3 sore"]


def make_todo_train(n: int = 220, seed: int = 7) -> list[str]:
    rng = random.Random(seed)
    out = set()
    while len(out) < n:
        task = rng.choice(TASKS)
        lead = rng.choice(VERB_LEAD)
        parts = []
        r = rng.random()
        if r < 0.25:                       # tanpa waktu sama sekali
            s = f"{lead}{task}"
        else:
            dl = rng.choice(DEADLINE)
            date = rng.choice(DATES)
            tm = rng.choice(TIMES) if rng.random() < 0.5 else ""
            when = f"{dl} {date} {tm}".strip()
            s = f"{lead}{task} {when}" if rng.random() < 0.7 else f"{when} {lead}{task}"
        out.add(" ".join(s.split()))
    return sorted(out)


# ---- DATA UJI TULISAN TANGAN (tidak ikut training) ----
TEST_TODO = [
    "kumpul tugas ML besok jam 5 sore",
    "beli buku statistik",
    "deadline laporan jarkom tanggal 12",
    "jangan lupa bayar fotokopian",
    "submit proposal sebelum jumat jam 12 siang",
    "ntar malem ngerjain tugas basis data",
    "cuci baju hari ini",
    "belajar buat kuis statistika besok",
    "print tugas kelompok tanggal 20",
    "harus balas email dosen pembimbing",
    "revisi makalah paling lambat lusa",
    "tugas pemrograman web deadline kamis jam 11 malam",
    "ambil laundry sore ini",
    "bikin slide presentasi sebelum rapat besok",
    "kerjain latihan soal bab 5",
]
TEST_NON_TODO = [  # jadwal + uang, termasuk yang mirip to-do
    "besok jam 5 rapat himpunan",
    "tanggal 8 jam 8 sampai 10 ada rapat tim",
    "lusa jam 9 ada kuliah pengantar bisnis",
    "kamis jam 3 sore sidang kelompok",
    "ada seminar karir hari jumat jam 1 siang",
    "sabtu jam 6 pagi lari bareng anak kos",
    "aku beli kopi 10 ribu",
    "tanggal 25 bayar listrik 150rb",
    "beli buku statistik 80 ribu",
    "print makalah 5 ribu",
    "bayar fotokopian 12rb",
    "dapat uang saku dari ortu 1 juta",
]
TEST_NON_TODO_LABEL = ["jadwal"] * 6 + ["uang"] * 6

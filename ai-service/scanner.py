import cv2
import numpy as np


def scan_lembar_jawaban(image_bytes: bytes) -> dict:
    """
    Menerima bytes gambar lembar jawaban, membaca dengan OpenCV,
    lalu mengembalikan hasil deteksi jawaban dalam bentuk dictionary.
    """
    # Ubah bytes gambar menjadi array numpy untuk dibaca OpenCV
    np_arr = np.frombuffer(image_bytes, np.uint8)
    img = cv2.imdecode(np_arr, cv2.IMREAD_COLOR)

    if img is None:
        return {"status": "error", "pesan": "Gambar tidak valid atau rusak"}

    tinggi, lebar = img.shape[:2]

    # Contoh kerangka hasil (sementara dummy sebelum algoritma OMR selesai)
    hasil_dummy = [
        {"nomor": 1, "jawaban": "A"},
        {"nomor": 2, "jawaban": "C"},
        {"nomor": 3, "jawaban": "B"},
        {"nomor": 4, "jawaban": "D"},
        {"nomor": 5, "jawaban": "A"},
    ]

    return {
        "status": "success",
        "resolusi": f"{lebar}x{tinggi}",
        "total_soal": len(hasil_dummy),
        "jawaban": hasil_dummy,
    }
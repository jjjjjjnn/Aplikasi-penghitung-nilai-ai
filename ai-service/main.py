from fastapi import FastAPI, File, UploadFile
from scanner import scan_lembar_jawaban

app = FastAPI(title="AI Service - Penghitung Nilai")


@app.get("/")
def root():
    return {"status": "online", "layanan": "AI Service Penghitung Nilai"}


@app.post("/scan")
async def scan_endpoint(file: UploadFile = File(...)):
    image_bytes = await file.read()
    hasil = scan_lembar_jawaban(image_bytes)
    return hasil
import io
import time
import numpy as np
import soundfile as sf
from fastapi import APIRouter, File, HTTPException, UploadFile
from fastapi.responses import JSONResponse
from pydantic import BaseModel
from modules.audio import load_audio, tts_base64
from modules.intent import normalize_text, predict_intent
from modules.search import search_with_gemini
from modules.stt import transcribe
from modules.logger import logger

router = APIRouter(tags=["audio"])

@router.post("/process-audio")
async def process_audio(file: UploadFile = File(...)):
    start = time.time()

    try:
        raw_bytes = await file.read()
        logger.info(f"Nhận audio: {len(raw_bytes)} bytes")
        audio = load_audio(raw_bytes)
        text = transcribe(audio)
        if not text:
            msg = "Xin lỗi, tôi không nghe rõ."
            return JSONResponse({
                "type": "error",
                "text": msg,
                "audio": tts_base64(msg)
            })
        intent = predict_intent(text)
        if intent == "control":
            normalized = normalize_text(text)
            logger.info(f"[Control] '{normalized}' (gốc: '{text}')")
            return JSONResponse({
                "type":     "control",
                "command":  normalized, 
                "original": text        
            })

        if intent == "search":
            answer = search_with_gemini(text)
            return JSONResponse({
                "type":   "search",
                "query":  text,    
                "answer": answer,  
                "audio":  tts_base64(answer)
            })

        msg = "Xin lỗi, tôi không hiểu."
        return JSONResponse({
            "type":  "unknown",
            "text":  msg,
            "audio": tts_base64(msg)
        })

    except Exception as exc:
        logger.error(f"Lỗi xử lý audio: {exc}", exc_info=True)
        raise HTTPException(status_code=500, detail=str(exc))

    finally:
        logger.info(f"Tổng thời gian: {time.time() - start:.2f}s")


class TTSRequest(BaseModel):
    text: str   
@router.post("/tts")
async def text_to_speech_endpoint(req: TTSRequest):
    if not req.text.strip():
        raise HTTPException(400, "Text không được rỗng")

    logger.info(f"[TTS] Yêu cầu: '{req.text}'")
    audio = tts_base64(req.text)

    if not audio:
        raise HTTPException(500, "Piper TTS thất bại")
    return {
        "audio": audio,    
        "text":  req.text
    }

@router.post("/test-audio")
async def test_audio(file: UploadFile = File(...)):
    try:
        raw_bytes = await file.read()
        with open("debug_audio.wav", "wb") as f:
            f.write(raw_bytes)
        audio, sr = sf.read(io.BytesIO(raw_bytes))
        audio_float = audio.astype(np.float32)
        return {
            "bytes_received": len(raw_bytes),
            "sample_rate":    sr,
            "shape":          list(audio.shape) if hasattr(audio, "shape") else "scalar",
            "dtype":          str(audio.dtype),
            "duration":       float(len(audio) / sr) if hasattr(audio, "__len__") else 0,
            "max_amplitude":  float(np.max(np.abs(audio_float))),
            "saved_to":       "debug_audio.wav",
        }
    except Exception as exc:
        return {"error": str(exc)}
# routes/health_routes.py
from fastapi import APIRouter
from modules.audio import text_to_speech
router = APIRouter(tags=["health"])
@router.get("/health")
def health():
    wav = text_to_speech("test")
    return {
        "tts_ok": wav is not None,
        "tts_bytes": len(wav) if wav else 0,
    }
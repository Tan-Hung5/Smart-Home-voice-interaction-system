# main.py
from fastapi import FastAPI
from modules.audio import text_to_speech
from modules.logger import logger
from routes import audio_router, intent_router, health_router

app = FastAPI(title="STT-TTS Server")
app.include_router(audio_router)
app.include_router(intent_router)
app.include_router(health_router)

if __name__ == "__main__":
    import uvicorn

    logger.info("Testing TTS on startup...")
    wav = text_to_speech("xin chào")
    logger.info(f"TTS test: {'Success' if wav else 'Failed'} – {len(wav) if wav else 0} bytes")

    uvicorn.run(app, host="0.0.0.0", port=8000)
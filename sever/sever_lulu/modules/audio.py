import io
import struct
import subprocess
import base64
from typing import Optional
import numpy as np
import soundfile as sf
from math import gcd
from scipy.signal import resample_poly
from config.settings import (
    TARGET_SR,
    PIPER_PATH,
    PIPER_MODEL,
    PIPER_CONFIG,
    PIPER_SAMPLE_RATE,
    PIPER_BITS_PER_SAMPLE,
    PIPER_CHANNELS,
    PIPER_TIMEOUT,
)
from modules.logger import logger

def load_audio(raw_bytes: bytes) -> np.ndarray:
    audio, sr = sf.read(io.BytesIO(raw_bytes))
    logger.info(f"Audio loaded: shape={audio.shape}, sr={sr}, dtype={audio.dtype}")
    if audio.ndim == 2:
        audio = audio.mean(axis=1)
    # Normalise
    audio = audio.astype(np.float32)
    max_val = np.max(np.abs(audio))
    if max_val > 0:
        audio = audio / max_val
    logger.info(
        f"Audio after norm: max={np.max(np.abs(audio)):.3f}, "
        f"duration={len(audio) / sr:.2f}s"
    )
    # Resample
    if sr != TARGET_SR:
        g = gcd(int(sr), int(TARGET_SR))
        audio = resample_poly(audio, TARGET_SR // g, sr // g).astype(np.float32)
        logger.info(f"Resampled {sr}Hz → {TARGET_SR}Hz")
    min_samples = int(TARGET_SR * 0.5)
    if len(audio) < min_samples:
        padding = np.zeros(min_samples - len(audio), dtype=np.float32)
        audio = np.concatenate([audio, padding])
        logger.info("Added padding for short audio")
    return audio
def create_wav_header(
    sample_rate: int,
    bits_per_sample: int,
    channels: int,
    data_size: int,
) -> bytes:
    byte_rate = sample_rate * channels * bits_per_sample // 8
    block_align = channels * bits_per_sample // 8

    header = struct.pack("<4sI4s", b"RIFF", 36 + data_size, b"WAVE")
    header += struct.pack(
        "<4sIHHIIHH",
        b"fmt ", 16, 1, channels, sample_rate, byte_rate, block_align, bits_per_sample,
    )
    header += struct.pack("<4sI", b"data", data_size)
    return header
# TTS 
def text_to_speech(text: str) -> Optional[bytes]:
    if not text.strip():
        return None
    logger.info(f"[TTS] Input: {text}")
    try:
        process = subprocess.Popen(
            [PIPER_PATH, "-m", PIPER_MODEL, "-c", PIPER_CONFIG, "--output-raw"],
            stdin=subprocess.PIPE,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
        )
        raw_audio, stderr = process.communicate(
            input=text.encode("utf-8"),
            timeout=PIPER_TIMEOUT,
        )
        if stderr:
            logger.info(f"[TTS] Piper info:\n{stderr.decode('utf-8', errors='ignore')}")

        if not raw_audio or len(raw_audio) < 100:
            logger.error("[TTS] No audio data received")
            return None
        wav_header = create_wav_header(
            PIPER_SAMPLE_RATE, PIPER_BITS_PER_SAMPLE, PIPER_CHANNELS, len(raw_audio)
        )
        wav_data = wav_header + raw_audio
        logger.info(f"[TTS] Success – {len(wav_data)} bytes")
        return wav_data
    except subprocess.TimeoutExpired:
        logger.error("[TTS] Piper process timeout")
        process.kill()
        return None
    except Exception as exc:
        logger.error(f"[TTS] Exception: {exc}")
        return None
def tts_base64(text: str) -> Optional[str]:
    wav = text_to_speech(text)
    return base64.b64encode(wav).decode() if wav else None
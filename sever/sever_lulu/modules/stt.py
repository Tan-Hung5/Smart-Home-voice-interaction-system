# modules/stt.py
import numpy as np
import sherpa_onnx
from config.settings import (
    SHERPA_ENCODER,
    SHERPA_DECODER,
    SHERPA_JOINER,
    SHERPA_TOKENS,
    SHERPA_NUM_THREADS,
    SHERPA_DECODING_METHOD,
    TARGET_SR,
)
from modules.logger import logger
logger.info("Loading sherpa-onnx STT model...")
_recognizer = sherpa_onnx.OfflineRecognizer.from_transducer(
    encoder=SHERPA_ENCODER,
    decoder=SHERPA_DECODER,
    joiner=SHERPA_JOINER,
    tokens=SHERPA_TOKENS,
    num_threads=SHERPA_NUM_THREADS,
    decoding_method=SHERPA_DECODING_METHOD,
)
logger.info("sherpa-onnx STT model loaded.")

def transcribe(audio: np.ndarray) -> str:
    samples = audio.astype(np.float32)

    stream = _recognizer.create_stream()
    stream.accept_waveform(TARGET_SR, samples)
    _recognizer.decode_stream(stream)

    text = stream.result.text.strip()
    logger.info(f"STT result: '{text}'")
    return text
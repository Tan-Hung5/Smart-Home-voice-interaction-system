# config/settings.py
import re
TARGET_SR: int = 16000
#piper TTS
PIPER_PATH = "/usr/local/bin/piper/piper"
PIPER_MODEL = "/app/models/vi_VN-vais1000-medium.onnx"
PIPER_CONFIG = "/app/models/vi_VN-vais1000-medium.onnx.json"
PIPER_SAMPLE_RATE: int = 22050
PIPER_BITS_PER_SAMPLE: int = 16
PIPER_CHANNELS: int = 1
PIPER_TIMEOUT: int = 20
# Model
INTENT_MODEL_PATH = "/app/models/model1.pkl"
VECTORIZER_PATH = "/app/models/tfidf1.pkl"
# sherpa-onnx STT (zipformer-vi-30M-int8)
_SHERPA_MODEL_DIR = "/app/models/sherpa-onnx-zipformer-vi-30M-2026-02-09"
SHERPA_ENCODER: str  = f"{_SHERPA_MODEL_DIR}/encoder.onnx"
SHERPA_DECODER: str  = f"{_SHERPA_MODEL_DIR}/decoder.onnx"
SHERPA_JOINER:  str  = f"{_SHERPA_MODEL_DIR}/joiner.onnx"
SHERPA_TOKENS:  str  = f"{_SHERPA_MODEL_DIR}/tokens.txt"
# _SHERPA_MODEL_DIR = "/app/models/sherpa-onnx-zipformer-vi-30M-int8-2026-02-09"
# SHERPA_ENCODER: str  = f"{_SHERPA_MODEL_DIR}/encoder.int8.onnx"
# SHERPA_DECODER: str  = f"{_SHERPA_MODEL_DIR}/decoder.onnx"
# SHERPA_JOINER:  str  = f"{_SHERPA_MODEL_DIR}/joiner.int8.onnx"
# SHERPA_TOKENS:  str  = f"{_SHERPA_MODEL_DIR}/tokens.txt"
SHERPA_NUM_THREADS:     int = 2
SHERPA_DECODING_METHOD: str = "greedy_search"
# Gemini
# GEMINI_API_KEY: str = "AIzaSyCuqMmvKXzPtJqHJO-CTFXnny0z5HzpBqY"
GEMINI_API_KEY: str = "AIzaSyBu6bveRmP-gWkTHPwnWj-wQUpBByam46E"
GEMINI_MODEL: str = "gemini-2.5-flash"
GEMINI_TEMPERATURE: float = 0.3
# intent labels
INTENT_LABEL_MAP: dict = {0: "control", 1: "search", 2: "unknown"}

#control
CONTROL_PATTERNS: dict = {
    r'\b(bật|mở|tắt|đóng|tăng|giảm|chuyển|đổi|quạt|đèn|tv|tivi|cửa|máy lạnh|điều hòa|nhạc|bài hát)\b': 'control',
    r'\b(bật đèn|tắt đèn|bật quạt|tắt quạt|mở cửa|đóng cửa|mở nhạc|tắt nhạc)\b': 'control',
}
#normalization
TEXT_REPLACEMENTS: dict = {
    "máy quạt": "quạt",
    "hoặc" : "bật",
    "hoạt" : "quạt",
    "cái quạt": "quạt",
    "bật lên": "bật",
    "bọc": "bật",
    "mở lên": "mở",
    "dừng lại": "dừng",
    "tắt đi": "tắt",
    "điều hòa": "máy lạnh",
    "đền": "đèn",
    "bóng đèn": "đèn",
    "đen": "đèn",
    "đeo": "đèn",
    "điện": "đèn",
    "điểm": "đèn",
}
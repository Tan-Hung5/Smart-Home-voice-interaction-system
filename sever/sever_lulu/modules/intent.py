# modules/intent.py
import re
import joblib
from config.settings import (
    INTENT_MODEL_PATH,
    VECTORIZER_PATH,
    CONTROL_PATTERNS,
    TEXT_REPLACEMENTS,
    INTENT_LABEL_MAP,
)
from modules.logger import logger
logger.info("Loading intent model...")
_intent_model = joblib.load(INTENT_MODEL_PATH)
_vectorizer = joblib.load(VECTORIZER_PATH)
#normalisation
def normalize_text(text: str) -> str:
    text = text.lower().strip()
    for old, new in TEXT_REPLACEMENTS.items():
        text = text.replace(old, new)
    text = re.sub(r"[^\w\s]", "", text)
    text = re.sub(r"\s+", " ", text).strip()
    return text

def is_control_command(text: str) -> bool:
    text_lower = text.lower()
    return any(re.search(pattern, text_lower) for pattern in CONTROL_PATTERNS)
# ML model
def _ml_predict(text: str) -> str:
    x = _vectorizer.transform([normalize_text(text)])
    label = _intent_model.predict(x)[0]
    result = INTENT_LABEL_MAP.get(label, "error")
    logger.info(f"[Intent] ML model: {result} (label={label})")
    return result

def predict_intent(text: str) -> str:
    if is_control_command(text):
        logger.info("[Intent] Rule-based detected: control")
        return "control"

    try:
        return _ml_predict(text)
    except Exception as exc:
        logger.error(f"[Intent] Model error: {exc}")
        return "unknown"
def debug_intent(text: str) -> dict:
    normalized = normalize_text(text)
    rule_control = is_control_command(text)
    ml_intent = None
    try:
        x = _vectorizer.transform([normalized])
        label = _intent_model.predict(x)[0]
        ml_intent = INTENT_LABEL_MAP.get(label, "error")
    except Exception as exc:
        ml_intent = f"error: {exc}"
    return {
        "input": text,
        "normalized": normalized,
        "rule_based_control": rule_control,
        "ml_prediction": ml_intent,
        "final_intent": predict_intent(text),
    }
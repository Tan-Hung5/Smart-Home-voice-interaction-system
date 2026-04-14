from google import genai

from config.settings import GEMINI_API_KEY, GEMINI_MODEL, GEMINI_TEMPERATURE
from modules.logger import logger
logger.info("Initializing Gemini client...")
_client = genai.Client(api_key=GEMINI_API_KEY)

def search_with_gemini(query: str) -> str:
    try:
        res = _client.models.generate_content(
            model=GEMINI_MODEL,
            contents=f"{query}. Trả lời ngắn gọn 1 câu, không thêm icon.",
            config={"temperature": GEMINI_TEMPERATURE},
        )
        return res.text.strip()
    except Exception as exc:
        logger.error(f"Gemini error: {exc}")
        return "Xin lỗi, tôi không thể trả lời ngay bây giờ."
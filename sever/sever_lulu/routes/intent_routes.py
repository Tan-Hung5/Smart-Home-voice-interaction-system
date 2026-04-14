# routes/intent_routes.py
from fastapi import APIRouter
from modules.intent import debug_intent
router = APIRouter(tags=["intent"])

@router.post("/test-intent")
async def test_intent(text: str):
    return debug_intent(text)

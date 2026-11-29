from typing import List, Optional
try:
    from pydantic import BaseModel, Field
except ImportError:
    # Lightweight fallback if pydantic not installed in basic environment
    class BaseModel:
        def __init__(self, **kwargs):
            for k, v in kwargs.items():
                setattr(self, k, v)
        def dict(self):
            return self.__dict__
    def Field(default=None, **kwargs):
        return default

class BookItem(BaseModel):
    id: int
    title: str
    category: str
    author: str
    description: str = ""

class RecommendationRequest(BaseModel):
    student_id: Optional[int] = None
    preferred_genres: List[str] = []
    query_context: str = ""
    top_n: int = 5

class RecommendedBook(BaseModel):
    book_id: int
    title: str
    author: str
    category: str
    similarity_score: float
    reason: str

class RecommendationResponse(BaseModel):
    student_name: str
    engine: str
    recommendations: List[RecommendedBook]
    explanation: str

class ChatRequest(BaseModel):
    student_id: Optional[int] = None
    query: str
    conversation_history: List[dict] = []

class ChatResponse(BaseModel):
    response: str
    model: str
    suggested_actions: List[str] = []
    recommended_books: List[dict] = []

import json
from typing import List, Dict, Any
from .config import settings
from .recommender import ContentRecommender
from .gemini_service import GeminiLibraryAssistant

# Initial Seed Books Corpus for AI Engine
INITIAL_BOOKS = [
    {
        "id": 1,
        "title": "Artificial Intelligence: A Modern Approach",
        "author": "Stuart Russell & Peter Norvig",
        "category": "Artificial Intelligence",
        "description": "Comprehensive guide to intelligent agents, search algorithms, heuristic methods, probability, machine learning, logic, and natural language processing."
    },
    {
        "id": 2,
        "title": "Clean Code: A Handbook of Agile Software Craftsmanship",
        "author": "Robert C. Martin",
        "category": "Software Engineering",
        "description": "Best practices for writing readable, maintainable, and clean object-oriented code, code smells, refactoring techniques, and unit testing."
    },
    {
        "id": 3,
        "title": "Designing Data-Intensive Applications",
        "author": "Martin Kleppmann",
        "category": "Database Systems",
        "description": "The principles and practical trade-offs behind reliable, scalable, and maintainable distributed data systems, storage engines, indexing, replication, and transactions."
    },
    {
        "id": 4,
        "title": "Introduction to Algorithms (CLRS)",
        "author": "Thomas H. Cormen",
        "category": "Data Structures & Algorithms",
        "description": "Fundamental algorithms, data structures, divide-and-conquer, graph algorithms, dynamic programming, sorting, and asymptotic analysis."
    },
    {
        "id": 5,
        "title": "Deep Learning and Neural Networks",
        "author": "Ian Goodfellow & Yoshua Bengio",
        "category": "Artificial Intelligence",
        "description": "Mathematical principles of deep neural networks, backpropagation, convolutional networks, transformers, optimization algorithms, and generative models."
    }
]

recommender = ContentRecommender()
recommender.fit_corpus(INITIAL_BOOKS)

gemini_assistant = GeminiLibraryAssistant()

try:
    from fastapi import FastAPI, HTTPException
    from fastapi.middleware.cors import CORSMiddleware
    from .models import RecommendationRequest, RecommendationResponse, ChatRequest, ChatResponse

    app = FastAPI(
        title="AI-Based Intelligent Library Recommendation Service",
        description="MCA Academic Project - Lavanya Sonawane (Roll 146)",
        version="1.0.0"
    )

    app.add_middleware(
        CORSMiddleware,
        allow_origins=["*"],
        allow_credentials=True,
        allow_methods=["*"],
        allow_headers=["*"],
    )

    @app.get("/health")
    def health_check():
        return {
            "status": "healthy",
            "gemini_configured": gemini_assistant.is_configured(),
            "corpus_size": len(recommender.corpus),
            "algorithm": "TF-IDF + Cosine Similarity"
        }

    @app.get("/api/ai/books")
    def get_books():
        return recommender.corpus

    @app.post("/api/ai/recommend")
    def get_recommendations(req: RecommendationRequest):
        results = recommender.recommend(
            query=req.query_context or "",
            preferred_genres=req.preferred_genres,
            top_n=req.top_n
        )
        return {
            "student_name": "Lavanya Sonawane",
            "engine": "TF-IDF & Cosine Similarity",
            "recommendations": results,
            "explanation": f"Ranked {len(results)} books based on vector space cosine similarity against reader profile."
        }

    @app.post("/api/ai/chat")
    def chat_with_assistant(req: ChatRequest):
        return gemini_assistant.generate_chat_response(
            user_query=req.query,
            history=req.conversation_history
        )

except ImportError:
    # Minimal handler if fastapi is not available in local Python interpreter
    app = None

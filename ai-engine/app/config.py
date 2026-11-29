import os

class Settings:
    PROJECT_NAME: str = "AI Library Intelligent Engine"
    VERSION: str = "1.0.0"
    API_PREFIX: str = "/api/ai"
    
    # Gemini Configuration
    GEMINI_API_KEY: str = os.getenv("GEMINI_API_KEY", "")
    GEMINI_MODEL: str = os.getenv("GEMINI_MODEL", "gemini-1.5-pro")
    GEMINI_TIMEOUT_SECONDS: int = int(os.getenv("GEMINI_TIMEOUT_SECONDS", "10"))
    
    # Backend URL
    BACKEND_URL: str = os.getenv("BACKEND_URL", "http://localhost:8080/api")
    
    # Recommendation
    DEFAULT_TOP_N: int = 5

settings = Settings()

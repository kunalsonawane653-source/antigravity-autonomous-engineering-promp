import json
import urllib.request
import urllib.error
from typing import Dict, Any, List
from .config import settings

class GeminiLibraryAssistant:
    """
    Secure Google Gemini API integration for intelligent library assistance.
    Ensures API key security, rate-limit tolerance, and graceful fallback.
    """

    SYSTEM_PROMPT = """
You are the AI Assistant for the Intelligent Library Management System (developed for MCA - First Semester, Student: Lavanya Sonawane, Roll 146).
Your job is to provide concise, accurate, helpful assistance regarding:
1. Book recommendations based on academic curriculum (Data Structures, AI, Databases, Software Engineering).
2. Library policies: max 3 books per student, 14-day borrowing duration, $2/day overdue fine.
3. Book search guidance, reservation queue mechanics, and reading suggestions.
Keep your answers professional, helpful, and concise. Never fabricate availability of items not in the catalog.
"""

    def __init__(self):
        self.api_key = settings.GEMINI_API_KEY
        self.model = settings.GEMINI_MODEL
        self.timeout = settings.GEMINI_TIMEOUT_SECONDS

    def is_configured(self) -> bool:
        return bool(self.api_key and len(self.api_key.strip()) > 10)

    def generate_chat_response(self, user_query: str, history: List[Dict[str, str]] = None) -> Dict[str, Any]:
        """Queries Google Gemini API or provides structured deterministic responses."""
        if not self.is_configured():
            return self._fallback_assistant_response(user_query)

        endpoint = f"https://generativelanguage.googleapis.com/v1beta/models/{self.model}:generateContent?key={self.api_key}"

        contents = []
        if history:
            for turn in history[-4:]:
                contents.append({
                    "role": "user" if turn.get("role") == "user" else "model",
                    "parts": [{"text": turn.get("content", "")}]
                })

        contents.append({
            "role": "user",
            "parts": [{"text": f"{self.SYSTEM_PROMPT}\n\nStudent Query: {user_query}"}]
        })

        payload = {
            "contents": contents,
            "generationConfig": {
                "temperature": 0.3,
                "maxOutputTokens": 500
            }
        }

        try:
            req = urllib.request.Request(
                endpoint,
                data=json.dumps(payload).encode("utf-8"),
                headers={"Content-Type": "application/json"}
            )
            with urllib.request.urlopen(req, timeout=self.timeout) as resp:
                data = json.loads(resp.read().decode("utf-8"))
                candidates = data.get("candidates", [])
                if candidates:
                    parts = candidates[0].get("content", {}).get("parts", [])
                    reply_text = "".join(p.get("text", "") for p in parts)
                    return {
                        "response": reply_text.strip(),
                        "model": self.model,
                        "suggested_actions": ["Search Catalog", "View My Loans", "Check Waitlist"]
                    }
        except (urllib.error.URLError, urllib.error.HTTPError, TimeoutError, Exception) as e:
            # Safe recovery on timeout / rate limits
            pass

        return self._fallback_assistant_response(user_query)

    def _fallback_assistant_response(self, query: str) -> Dict[str, Any]:
        q_lower = query.lower()
        if "fine" in q_lower or "due" in q_lower or "rule" in q_lower:
            ans = "Library Policy: Borrow duration is 14 days. Overdue fine is $2.00 per day. Students may borrow up to 3 books simultaneously. Unpaid fines must be cleared before issuing new titles."
            actions = ["View My Fines", "Borrowing Rules"]
        elif "recommend" in q_lower or "ai" in q_lower or "machine learning" in q_lower:
            ans = "For AI & Machine Learning, I recommend 'Artificial Intelligence: A Modern Approach' by Russell & Norvig and 'Deep Learning' by Goodfellow. You can check availability directly in the catalog."
            actions = ["View AI Books", "Reserve Copy"]
        elif "reserve" in q_lower or "waitlist" in q_lower:
            ans = "If all copies of a book are currently issued, you can join the FIFO reservation queue. When a copy is returned, it is automatically held for you for 48 hours."
            actions = ["Check Waitlist Queue", "Browse Catalog"]
        elif "clean code" in q_lower or "software" in q_lower or "design" in q_lower:
            ans = "For software engineering and architecture, check out 'Clean Code' by Robert C. Martin and 'Designing Data-Intensive Applications' by Martin Kleppmann."
            actions = ["Search 'Clean Code'", "Search 'Data-Intensive'"]
        else:
            ans = f"Hello! I am your Intelligent Library Assistant. I can help you search our catalog, check borrowing limits, calculate fines, or recommend textbooks for your MCA curriculum."
            actions = ["Search Catalog", "View Recommendations", "Check Loan Status"]

        return {
            "response": ans,
            "model": "Library-Assistant-Deterministic",
            "suggested_actions": actions
        }

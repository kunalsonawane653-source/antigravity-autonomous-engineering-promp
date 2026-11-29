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
        recommended_books = []
        
        if "fine" in q_lower or "due" in q_lower or "rule" in q_lower or "policy" in q_lower:
            ans = "Library Policy: Borrow duration is 14 days. Overdue fine is $2.00 per day. Students may borrow up to 3 books simultaneously. Unpaid fines must be cleared before issuing new titles."
            actions = ["View My Fines", "Borrowing Rules", "Browse Catalog"]
        elif "clean code" in q_lower or "software engineering" in q_lower or "craftsmanship" in q_lower or "refactor" in q_lower:
            ans = "For software engineering and craftsmanship, I recommend 'Clean Code' by Robert C. Martin and 'Designing Data-Intensive Applications' by Martin Kleppmann. They are essential for software architecture and clean design."
            recommended_books = [
                {
                    "id": 2,
                    "title": "Clean Code: A Handbook of Agile Software Craftsmanship",
                    "author": "Robert C. Martin",
                    "category": "Software Engineering",
                    "score": 0.95,
                    "shelfLocation": "Stack SE-02",
                    "reason": "Covers readability, SOLID design principles, and refactoring techniques essential for software engineers."
                },
                {
                    "id": 3,
                    "title": "Designing Data-Intensive Applications",
                    "author": "Martin Kleppmann",
                    "category": "Database Systems",
                    "score": 0.88,
                    "shelfLocation": "Stack DB-03",
                    "reason": "Exemplary architectural reference on reliability, scalability, and distributed software systems."
                }
            ]
            actions = ["Reserve Clean Code", "View Software Engineering", "Check Shelf Locations"]
        elif "database" in q_lower or "sql" in q_lower or "distributed" in q_lower or "storage" in q_lower:
            ans = "For databases and data engineering, 'Designing Data-Intensive Applications' by Martin Kleppmann is the gold standard. It covers replication, partitioning, transactions, and modern stream architectures."
            recommended_books = [
                {
                    "id": 3,
                    "title": "Designing Data-Intensive Applications",
                    "author": "Martin Kleppmann",
                    "category": "Database Systems",
                    "score": 0.98,
                    "shelfLocation": "Stack DB-03",
                    "reason": "Primary reference for distributed database architectures, ACID semantics, and high scalability."
                }
            ]
            actions = ["Reserve DDIA", "View Database Catalog", "Find Similar Titles"]
        elif "algorithm" in q_lower or "dsa" in q_lower or "clrs" in q_lower or "data structure" in q_lower or "exam" in q_lower:
            ans = "For algorithms and data structures, 'Introduction to Algorithms (CLRS)' by Thomas H. Cormen is the most comprehensive textbook for your MCA 1st Semester curriculum and technical interviews."
            recommended_books = [
                {
                    "id": 4,
                    "title": "Introduction to Algorithms (CLRS)",
                    "author": "Thomas H. Cormen",
                    "category": "Data Structures & Algorithms",
                    "score": 0.96,
                    "shelfLocation": "Stack AL-04",
                    "reason": "Core required textbook for MCA Semester 1 data structures, dynamic programming, and complexity analysis."
                }
            ]
            actions = ["Reserve CLRS", "View Algorithms Section", "Check Loan Status"]
        elif "ai" in q_lower or "machine learning" in q_lower or "deep learning" in q_lower or "neural" in q_lower or "recommend" in q_lower:
            ans = "For AI & Machine Learning, I highly recommend 'Artificial Intelligence: A Modern Approach' by Russell & Norvig and 'Deep Learning' by Goodfellow & Bengio. Both provide strong theoretical depth and practical foundations."
            recommended_books = [
                {
                    "id": 1,
                    "title": "Artificial Intelligence: A Modern Approach",
                    "author": "Stuart Russell & Peter Norvig",
                    "category": "Artificial Intelligence",
                    "score": 0.96,
                    "shelfLocation": "Stack AI-01",
                    "reason": "Comprehensive textbook covering intelligent agents, search, probabilistic reasoning, and ML foundations."
                },
                {
                    "id": 5,
                    "title": "Deep Learning and Neural Networks",
                    "author": "Ian Goodfellow & Yoshua Bengio",
                    "category": "Artificial Intelligence",
                    "score": 0.93,
                    "shelfLocation": "Stack AI-02",
                    "reason": "Advanced exploration of neural networks, backpropagation, and transformer architectures."
                }
            ]
            actions = ["Reserve AI Modern Approach", "View Deep Learning", "Browse AI Shelf"]
        elif "reserve" in q_lower or "waitlist" in q_lower:
            ans = "If all copies of a book are currently issued, you can join the FIFO reservation queue. When a copy is returned, it is automatically held for you for 48 hours."
            actions = ["Check Waitlist Queue", "Browse Catalog"]
        else:
            ans = "Hello Lavanya! I am your AI Book Recommendation Assistant for MCA First Semester. Tell me what subject or technology you'd like to study (AI, Algorithms, Clean Code, or Databases), and I'll find the best books for you!"
            recommended_books = [
                {
                    "id": 1,
                    "title": "Artificial Intelligence: A Modern Approach",
                    "author": "Stuart Russell & Peter Norvig",
                    "category": "Artificial Intelligence",
                    "score": 0.94,
                    "shelfLocation": "Stack AI-01",
                    "reason": "Matched with MCA 1st Sem core curriculum."
                },
                {
                    "id": 4,
                    "title": "Introduction to Algorithms (CLRS)",
                    "author": "Thomas H. Cormen",
                    "category": "Data Structures & Algorithms",
                    "score": 0.91,
                    "shelfLocation": "Stack AL-04",
                    "reason": "Essential foundation for computational analysis."
                }
            ]
            actions = ["Recommend AI Books", "Recommend Algorithms", "Recommend Clean Code"]

        return {
            "response": ans,
            "model": "Library-Assistant-Deterministic",
            "suggested_actions": actions,
            "recommended_books": recommended_books
        }

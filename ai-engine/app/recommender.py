import re
import math
from typing import List, Dict, Tuple, Any

class ContentRecommender:
    """
    TF-IDF and Cosine Similarity Content-Based Recommendation Engine.
    Uses scikit-learn when available, or built-in numerical implementation.
    """

    STOP_WORDS = {
        "a", "about", "above", "after", "again", "against", "all", "am", "an", "and", "any", "are",
        "aren't", "as", "at", "be", "because", "been", "before", "being", "below", "between", "both",
        "but", "by", "can't", "cannot", "could", "couldn't", "did", "didn't", "do", "does", "doesn't",
        "doing", "don't", "down", "during", "each", "few", "for", "from", "further", "had", "hadn't",
        "has", "hasn't", "have", "haven't", "having", "he", "he'd", "he'll", "he's", "her", "here",
        "here's", "hers", "herself", "him", "himself", "his", "how", "how's", "i", "i'd", "i'll",
        "i'm", "i've", "if", "in", "into", "is", "isn't", "it", "it's", "its", "itself", "let's",
        "me", "more", "most", "mustn't", "my", "myself", "no", "nor", "not", "of", "off", "on", "once",
        "only", "or", "other", "ought", "our", "ours", "ourselves", "out", "over", "own", "same",
        "shan't", "she", "she'd", "she'll", "she's", "should", "shouldn't", "so", "some", "such",
        "than", "that", "that's", "the", "their", "theirs", "them", "themselves", "then", "there",
        "there's", "these", "they", "they'd", "they'll", "they're", "they've", "this", "those",
        "through", "to", "too", "under", "until", "up", "very", "was", "wasn't", "we", "we'd",
        "we'll", "we're", "we've", "were", "weren't", "what", "what's", "when", "when's", "where",
        "where's", "which", "while", "who", "who's", "whom", "why", "why's", "with", "won't",
        "would", "wouldn't", "you", "you'd", "you'll", "you're", "you've", "your", "yours"
    }

    def __init__(self):
        self.corpus: List[Dict[str, Any]] = []
        self.vocabulary: Dict[str, int] = {}
        self.idf_weights: Dict[str, float] = {}
        self.tfidf_matrix: List[List[float]] = []
        self._use_sklearn = False

        try:
            from sklearn.feature_extraction.text import TfidfVectorizer
            from sklearn.metrics.pairwise import cosine_similarity
            self._TfidfVectorizer = TfidfVectorizer
            self._cosine_similarity = cosine_similarity
            self._use_sklearn = True
        except ImportError:
            self._use_sklearn = False

    def tokenize(self, text: str) -> List[str]:
        words = re.findall(r'\b[a-zA-Z]{2,}\b', text.lower())
        return [w for w in words if w not in self.STOP_WORDS]

    def fit_corpus(self, books: List[Dict[str, Any]]):
        """Prepares and vectorizes the corpus of books."""
        self.corpus = books
        if not books:
            self.vocabulary = {}
            self.idf_weights = {}
            self.tfidf_matrix = []
            return

        documents = []
        for b in books:
            doc = f"{b.get('title', '')} {b.get('category', '')} {b.get('author', '')} {b.get('description', '')}"
            documents.append(doc)

        if self._use_sklearn:
            self._vectorizer = self._TfidfVectorizer(stop_words='english')
            self._tfidf_mat = self._vectorizer.fit_transform(documents)
            return

        # Built-in TF-IDF calculation
        num_docs = len(documents)
        doc_tokens = [self.tokenize(doc) for doc in documents]
        
        # Build vocabulary
        vocab = {}
        for tokens in doc_tokens:
            for token in tokens:
                if token not in vocab:
                    vocab[token] = len(vocab)
        self.vocabulary = vocab

        # Calculate document frequencies
        df = {token: 0 for token in self.vocabulary}
        for tokens in doc_tokens:
            unique_in_doc = set(tokens)
            for token in unique_in_doc:
                df[token] += 1

        # Smooth IDF: ln((1 + N) / (1 + df)) + 1
        self.idf_weights = {
            token: math.log((1 + num_docs) / (1 + df[token])) + 1.0
            for token in self.vocabulary
        }

        # Calculate TF-IDF vectors with L2 normalization
        self.tfidf_matrix = []
        for tokens in doc_tokens:
            vec = self._vectorize_tokens(tokens)
            self.tfidf_matrix.append(vec)

    def _vectorize_tokens(self, tokens: List[str]) -> List[float]:
        tf = {}
        for token in tokens:
            if token in self.vocabulary:
                tf[token] = tf.get(token, 0) + 1

        vector = [0.0] * len(self.vocabulary)
        for token, count in tf.items():
            idx = self.vocabulary[token]
            vector[idx] = count * self.idf_weights.get(token, 1.0)

        # L2 normalize
        norm = math.sqrt(sum(v * v for v in vector))
        if norm > 0:
            vector = [v / norm for v in vector]
        return vector

    def cosine_similarity_score(self, vec_a: List[float], vec_b: List[float]) -> float:
        """Calculates cosine similarity between two normalized vectors."""
        if not vec_a or not vec_b or len(vec_a) != len(vec_b):
            return 0.0
        return sum(a * b for a, b in zip(vec_a, vec_b))

    def recommend(self, query: str, preferred_genres: List[str] = None, top_n: int = 5) -> List[Dict[str, Any]]:
        """Returns top N book recommendations matching query and preferences."""
        if not self.corpus:
            return []

        expanded_query = query + " " + " ".join(preferred_genres or [])
        
        if self._use_sklearn and hasattr(self, '_vectorizer'):
            query_vec = self._vectorizer.transform([expanded_query])
            scores = self._cosine_similarity(query_vec, self._tfidf_mat).flatten()
            results = []
            for i, score in enumerate(scores):
                b = self.corpus[i]
                results.append({
                    "book_id": b.get("id"),
                    "title": b.get("title"),
                    "author": b.get("author"),
                    "category": b.get("category"),
                    "similarity_score": round(float(score), 4),
                    "reason": f"Matched themes in {b.get('category')} ({round(float(score)*100, 1)}% similarity)"
                })
        else:
            query_tokens = self.tokenize(expanded_query)
            query_vec = self._vectorize_tokens(query_tokens)

            results = []
            for i, doc_vec in enumerate(self.tfidf_matrix):
                b = self.corpus[i]
                sim = self.cosine_similarity_score(query_vec, doc_vec)
                
                # Bonus if genre matches preference
                if preferred_genres and b.get("category") in preferred_genres:
                    sim = min(1.0, sim + 0.15)

                results.append({
                    "book_id": b.get("id"),
                    "title": b.get("title"),
                    "author": b.get("author"),
                    "category": b.get("category"),
                    "similarity_score": round(float(sim), 4),
                    "reason": f"TF-IDF content match with {b.get('category')} (Score: {round(float(sim), 3)})"
                })

        # Sort descending by score
        results.sort(key=lambda x: x["similarity_score"], reverse=True)
        return results[:top_n]

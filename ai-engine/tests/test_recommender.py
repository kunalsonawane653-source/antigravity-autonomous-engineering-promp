import unittest
from app.recommender import ContentRecommender

class TestContentRecommender(unittest.TestCase):

    def setUp(self):
        self.recommender = ContentRecommender()
        self.sample_books = [
            {
                "id": 1,
                "title": "Artificial Intelligence Modern Approach",
                "category": "Artificial Intelligence",
                "author": "Russell Norvig",
                "description": "Intelligent agents search machine learning heuristics"
            },
            {
                "id": 2,
                "title": "Clean Code",
                "category": "Software Engineering",
                "author": "Robert Martin",
                "description": "Refactoring software craftsmanship agile principles"
            },
            {
                "id": 3,
                "title": "Designing Data-Intensive Applications",
                "category": "Database Systems",
                "author": "Martin Kleppmann",
                "description": "Storage engines replication distributed systems transactions"
            }
        ]
        self.recommender.fit_corpus(self.sample_books)

    def test_vocabulary_and_idf_weights(self):
        self.assertGreater(len(self.recommender.vocabulary), 0)
        self.assertIn("intelligence", self.recommender.vocabulary)
        self.assertIn("refactoring", self.recommender.vocabulary)
        self.assertIn("replication", self.recommender.vocabulary)

    def test_cosine_similarity_identity(self):
        # A vector compared to itself should yield similarity ~ 1.0
        vec = self.recommender.tfidf_matrix[0]
        score = self.recommender.cosine_similarity_score(vec, vec)
        self.assertAlmostEqual(score, 1.0, places=4)

    def test_recommend_ai_query(self):
        # Searching for 'machine learning agents' should rank Book 1 first
        recommendations = self.recommender.recommend(query="machine learning agents", top_n=3)
        self.assertTrue(len(recommendations) > 0)
        top_book = recommendations[0]
        self.assertEqual(top_book["book_id"], 1)
        self.assertEqual(top_book["category"], "Artificial Intelligence")
        self.assertGreater(top_book["similarity_score"], 0.0)

    def test_recommend_clean_code_query(self):
        # Searching for 'refactoring' should rank Clean Code first
        recommendations = self.recommender.recommend(query="clean software refactoring", top_n=2)
        top_book = recommendations[0]
        self.assertEqual(top_book["book_id"], 2)
        self.assertEqual(top_book["title"], "Clean Code")

    def test_recommend_with_preferred_genre(self):
        # Preferring Database Systems should boost Book 3
        recommendations = self.recommender.recommend(
            query="systems",
            preferred_genres=["Database Systems"],
            top_n=3
        )
        self.assertEqual(recommendations[0]["category"], "Database Systems")

    def test_empty_corpus_handling(self):
        empty_rec = ContentRecommender()
        empty_rec.fit_corpus([])
        results = empty_rec.recommend("any query")
        self.assertEqual(results, [])

if __name__ == "__main__":
    unittest.main()

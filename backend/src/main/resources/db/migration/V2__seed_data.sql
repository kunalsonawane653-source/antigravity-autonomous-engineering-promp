-- Flyway Migration: V2 Seed Data
-- Initial data for Lavanya Sonawane (MCA - 1st Sem, Roll 146) Library Project

-- 1. Insert Initial Users (Passwords bcrypt hashed for 'password123')
INSERT INTO users (id, username, password, full_name, email, role, enabled) VALUES
(1, 'admin', '$2a$10$wN3bYn1qY2rX3p.j87mQ7.5vFvH/C8kS6U6XUvG4E2vX2uL6j1W8u', 'Head Administrator', 'admin@library.edu', 'ROLE_ADMIN', TRUE),
(2, 'librarian', '$2a$10$wN3bYn1qY2rX3p.j87mQ7.5vFvH/C8kS6U6XUvG4E2vX2uL6j1W8u', 'Chief Librarian', 'librarian@library.edu', 'ROLE_LIBRARIAN', TRUE),
(3, 'lavanya', '$2a$10$wN3bYn1qY2rX3p.j87mQ7.5vFvH/C8kS6U6XUvG4E2vX2uL6j1W8u', 'Lavanya Sonawane', 'lavanya.sonawane@mca.edu', 'ROLE_STUDENT', TRUE),
(4, 'rahul', '$2a$10$wN3bYn1qY2rX3p.j87mQ7.5vFvH/C8kS6U6XUvG4E2vX2uL6j1W8u', 'Rahul Verma', 'rahul.verma@mca.edu', 'ROLE_STUDENT', TRUE)
ON CONFLICT (id) DO NOTHING;

-- 2. Insert Students
INSERT INTO students (id, user_id, roll_number, department, semester, active_issue_count, max_allowed_issues) VALUES
(1, 3, '146', 'MCA - Computer Applications', 'First Semester', 1, 3),
(2, 4, '147', 'MCA - Computer Applications', 'First Semester', 0, 3)
ON CONFLICT (id) DO NOTHING;

-- 3. Insert Categories
INSERT INTO categories (id, name, description) VALUES
(1, 'Artificial Intelligence', 'Machine learning, deep learning, NLP, neural networks and intelligent agents'),
(2, 'Software Engineering', 'System design, agile methodologies, clean architecture, refactoring and DevOps'),
(3, 'Database Systems', 'Distributed databases, relational theory, query optimization and ACID transactions'),
(4, 'Data Structures & Algorithms', 'Fundamental algorithms, asymptotic analysis, trees, graphs, dynamic programming')
ON CONFLICT (id) DO NOTHING;

-- 4. Insert Authors
INSERT INTO authors (id, name, biography) VALUES
(1, 'Stuart Russell & Peter Norvig', 'World renowned artificial intelligence researchers and authors of the standard textbook.'),
(2, 'Robert C. Martin', 'Uncle Bob, prominent software engineer and author of Clean Code and Clean Architecture.'),
(3, 'Martin Kleppmann', 'Researcher in distributed systems at University of Cambridge and author of DDIA.'),
(4, 'Thomas H. Cormen', 'Co-author of Introduction to Algorithms (CLRS), professor of computer science.')
ON CONFLICT (id) DO NOTHING;

-- 5. Insert Books
INSERT INTO books (id, title, isbn, category_id, author_id, description, publication_year, total_copies, available_copies) VALUES
(1, 'Artificial Intelligence: A Modern Approach', '9780136042594', 1, 1, 'The definitive introduction to the theory and practice of artificial intelligence, search algorithms, knowledge representation, probabilistic reasoning, machine learning, and natural language processing.', 2020, 3, 2),
(2, 'Clean Code: A Handbook of Agile Software Craftsmanship', '9780132350884', 2, 2, 'Best practices for writing readable, maintainable, and robust object-oriented software with practical code smells and refactoring recipes.', 2008, 4, 3),
(3, 'Designing Data-Intensive Applications', '9781449373320', 3, 3, 'The definitive guide to the architecture, scalability, consistency, replication, partitioning, and reliability of modern distributed data systems.', 2017, 3, 2),
(4, 'Introduction to Algorithms (CLRS)', '9780262033848', 4, 4, 'Comprehensive exploration of data structures, sorting, graph algorithms, dynamic programming, and computational complexity analysis.', 2009, 5, 4),
(5, 'Deep Learning and Neural Networks', '9780262035613', 1, 1, 'Mathematical foundations of backpropagation, convolutional networks, transformers, sequence modeling, and generative AI architectures.', 2016, 2, 2)
ON CONFLICT (id) DO NOTHING;

-- 6. Insert Book Copies
INSERT INTO book_copies (id, barcode, book_id, status, shelf_location) VALUES
(1, 'BC-AI-001', 1, 'ISSUED', 'Stack AI-01'),
(2, 'BC-AI-002', 1, 'AVAILABLE', 'Stack AI-01'),
(3, 'BC-AI-003', 1, 'AVAILABLE', 'Stack AI-01'),
(4, 'BC-SE-001', 2, 'AVAILABLE', 'Stack SE-02'),
(5, 'BC-SE-002', 2, 'AVAILABLE', 'Stack SE-02'),
(6, 'BC-SE-003', 2, 'AVAILABLE', 'Stack SE-02'),
(7, 'BC-SE-004', 2, 'AVAILABLE', 'Stack SE-02'),
(8, 'BC-DB-001', 3, 'AVAILABLE', 'Stack DB-03'),
(9, 'BC-DB-002', 3, 'AVAILABLE', 'Stack DB-03'),
(10, 'BC-DB-003', 3, 'AVAILABLE', 'Stack DB-03'),
(11, 'BC-AL-001', 4, 'AVAILABLE', 'Stack AL-04'),
(12, 'BC-AL-002', 4, 'AVAILABLE', 'Stack AL-04'),
(13, 'BC-AL-003', 4, 'AVAILABLE', 'Stack AL-04'),
(14, 'BC-AL-004', 4, 'AVAILABLE', 'Stack AL-04'),
(15, 'BC-AL-005', 4, 'AVAILABLE', 'Stack AL-04'),
(16, 'BC-DL-001', 5, 'AVAILABLE', 'Stack AI-02'),
(17, 'BC-DL-002', 5, 'AVAILABLE', 'Stack AI-02')
ON CONFLICT (id) DO NOTHING;

-- 7. Insert Active Issue Record for Student Lavanya Sonawane
INSERT INTO issue_records (id, student_id, copy_id, issue_date, due_date, status, issued_by_user_id) VALUES
(1, 1, 1, CURRENT_DATE - INTERVAL '10 days', CURRENT_DATE + INTERVAL '4 days', 'ACTIVE', 2)
ON CONFLICT (id) DO NOTHING;

-- Reset sequences
SELECT setval('users_id_seq', (SELECT MAX(id) FROM users));
SELECT setval('students_id_seq', (SELECT MAX(id) FROM students));
SELECT setval('categories_id_seq', (SELECT MAX(id) FROM categories));
SELECT setval('authors_id_seq', (SELECT MAX(id) FROM authors));
SELECT setval('books_id_seq', (SELECT MAX(id) FROM books));
SELECT setval('book_copies_id_seq', (SELECT MAX(id) FROM book_copies));
SELECT setval('issue_records_id_seq', (SELECT MAX(id) FROM issue_records));

# AI-Based Intelligent Library Management System

**Student:** Lavanya Sonawane  
**Class:** MCA – First Semester  
**Roll Number:** 146  
**Project Type:** Individual Academic Project  
**Repository:** `kunalsonawane653-source/antigravity-autonomous-engineering-promp`  
**Live Application Preview:** [Open Interactive System Preview](https://antigravity.luch.dev/site/2d3e80bb-a33f-48c5-b4cc-dfc99cf31691/a6c29f7fa227b86bf922aab1/)

---

## 🏛️ System Architecture

```
                  ┌──────────────────────────────────────────────┐
                  │      Interactive Responsive Web Frontend     │
                  │   (Catalog, Desk, Waitlist, AI Chat Widget)  │
                  └──────────────────────┬───────────────────────┘
                                         │
                   REST APIs & JWT Auth  │  JSON / HTTP
                                         ▼
                  ┌──────────────────────────────────────────────┐
                  │          Java 21 Spring Boot Backend         │
                  │      (Controllers, Services, Security)       │
                  └──────────────┬──────────────────┬────────────┘
                                 │                  │
                Flyway & JPA / SQL                  │ REST / JSON
                                 ▼                  ▼
                  ┌──────────────────────┐   ┌───────────────────────────┐
                  │ PostgreSQL Database  │   │     Python AI Engine      │
                  │ (Tables, Seed Data)  │   │  (TF-IDF, Cosine, Gemini) │
                  └──────────────────────┘   └───────────────────────────┘
```

---

## 🚀 Key Features

1. **Curriculum-Aware Book Discovery:** Real-time catalog search filtering by title, ISBN, author, and categories tailored for MCA students.
2. **AI Recommendation Engine:** Content-based recommendation system computing **TF-IDF vectors** and **Cosine Similarity** to match reading preferences and active loans.
3. **Conversational AI Book Recommendation Chatbot:**
   - Dedicated **AI Book Advisor** navigation tab and synchronized floating AI Assistant widget.
   - Natural language recommendation matching powered by **TF-IDF Vector Space & Google Gemini**.
   - Embeds interactive **Book Recommendation Cards** inside conversation threads featuring similarity match scores (e.g., 96% Match), curriculum reasoning, and real-time stack inventory.
   - One-click actions directly inside chat: **View in Catalog**, **Reserve Copy (FIFO)**, **Quick Issue**, and **More Like This**.
   - Guided Recommendation Finder quiz supporting domain filtering, difficulty level, and available-only toggles.
4. **Enforced Borrowing Rules:** Strict business logic enforcing:
   - Maximum **3 books** per student.
   - Standard **14-day loan term**.
   - **$2.00/day overdue fine** calculation.
   - Automatic loan restriction when unpaid overdue fines exist.
5. **FIFO Reservation Queue:** When all copies of a book are issued, students join a First-In-First-Out queue. When a copy is returned, it is automatically held for the next student for 48 hours.
6. **Immutable Audit Trails:** Every administrative and circulation operation is logged with user identity and timestamp.

---

## 💻 Tech Stack

- **Backend:** Java 21, Spring Boot 3.2.3, Maven (`mvnw`, `mvnw.cmd`), Spring Data JPA, Spring Security, Hibernate, Flyway.
- **Database:** PostgreSQL (with H2 in-memory mode supported for offline tests).
- **AI Engine:** Python 3.12 / 3.11, FastAPI, Scikit-learn, Numpy, Google Gemini API.
- **Frontend:** HTML5, CSS3 (Modern Glassmorphism & Responsive Flexbox/Grid), JavaScript (ES6+).
- **Testing:** JUnit 5, Mockito, Python unittest & pytest.

---

## 🛠️ Getting Started

### 1. View Frontend Directly
Open `index.html` in any browser or visit the live link:
[https://antigravity.luch.dev/site/2d3e80bb-a33f-48c5-b4cc-dfc99cf31691/a6c29f7fa227b86bf922aab1/](https://antigravity.luch.dev/site/2d3e80bb-a33f-48c5-b4cc-dfc99cf31691/a6c29f7fa227b86bf922aab1/)

### 2. Run Java Spring Boot Backend
```bash
cd backend
# Windows:
mvnw.cmd clean spring-boot:run
# Linux / macOS:
./mvnw clean spring-boot:run
```
Backend runs at `http://localhost:8080/api`.

### 3. Run Python AI Engine
```bash
cd ai-engine
pip install -r requirements.txt
uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```
API Documentation available at `http://localhost:8000/docs`.

### 4. Run Verification Tests
```bash
# Python AI Tests:
cd ai-engine
python3 -m unittest discover tests -v

# System Artifact Integrity Verification:
python3 tests/verify_system.py
```

---

## 📋 Academic Details
- **Student Name:** Lavanya Sonawane
- **Roll Number:** 146
- **Class:** MCA – First Semester
- **Progress Report:** See [ENGINEERING_PROGRESS.md](file:///home/agent/workspace/docs/ENGINEERING_PROGRESS.md)

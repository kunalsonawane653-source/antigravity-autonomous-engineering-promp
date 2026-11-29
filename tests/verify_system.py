#!/usr/bin/env python3
"""
System-level verification script for AI-Based Intelligent Library Management System.
Student: Lavanya Sonawane (MCA - 1st Semester, Roll 146)
"""

import os
import sys

def check_file(path, desc):
    exists = os.path.exists(path)
    status = "PASS" if exists else "FAIL"
    size = os.path.getsize(path) if exists else 0
    print(f"[{status}] {desc}: {path} ({size} bytes)")
    return exists

def main():
    print("=================================================================")
    print("AI-BASED INTELLIGENT LIBRARY MANAGEMENT SYSTEM - AUDIT VERIFICATION")
    print("Student: Lavanya Sonawane | Roll No: 146 | MCA First Semester")
    print("=================================================================\n")

    files_to_check = [
        # Backend Core
        ("backend/pom.xml", "Maven Configuration"),
        ("backend/mvnw", "Maven Wrapper Script (Unix)"),
        ("backend/mvnw.cmd", "Maven Wrapper Script (Windows)"),
        ("backend/src/main/resources/application.yml", "Spring Boot Application Config"),
        ("backend/src/main/resources/db/migration/V1__initial_schema.sql", "Flyway Migration V1"),
        ("backend/src/main/resources/db/migration/V2__seed_data.sql", "Flyway Migration V2"),
        ("backend/src/main/java/com/library/LibraryManagementApplication.java", "Spring Boot Main Class"),
        ("backend/src/main/java/com/library/config/SecurityConfig.java", "Spring Security Config"),
        ("backend/src/main/java/com/library/entity/Book.java", "Book Entity"),
        ("backend/src/main/java/com/library/entity/Student.java", "Student Entity"),
        ("backend/src/main/java/com/library/entity/IssueRecord.java", "Issue Record Entity"),
        ("backend/src/main/java/com/library/entity/Fine.java", "Fine Entity"),
        ("backend/src/main/java/com/library/entity/Reservation.java", "Reservation Entity"),
        ("backend/src/main/java/com/library/service/IssueService.java", "Issue Service Business Logic"),
        ("backend/src/main/java/com/library/service/ReturnService.java", "Return Service & Overdue Calc"),
        ("backend/src/main/java/com/library/service/AiIntegrationService.java", "AI Integration Bridge"),
        ("backend/src/main/java/com/library/dto/ChatRequestDto.java", "Chat Request DTO"),
        ("backend/src/main/java/com/library/dto/ChatResponseDto.java", "Chat Response DTO"),
        ("backend/src/test/java/com/library/BookServiceTest.java", "Java Unit Test - Book Service"),
        ("backend/src/test/java/com/library/IssueServiceTest.java", "Java Unit Test - Issue Service"),
        ("backend/src/test/java/com/library/AiIntegrationServiceTest.java", "Java Unit Test - AI Service & Chat"),

        # AI Engine
        ("ai-engine/requirements.txt", "AI Engine Dependencies"),
        ("ai-engine/app/config.py", "AI Settings & Gemini Config"),
        ("ai-engine/app/recommender.py", "TF-IDF & Cosine Similarity Engine"),
        ("ai-engine/app/gemini_service.py", "Google Gemini Assistant Client"),
        ("ai-engine/app/main.py", "FastAPI Endpoints"),
        ("ai-engine/tests/test_recommender.py", "Recommender Unit Tests"),
        ("ai-engine/tests/test_gemini_service.py", "Gemini Service Unit Tests"),

        # Frontend
        ("index.html", "Root Web Interface (Live Preview Entrypoint)"),
        ("frontend/index.html", "Frontend Template"),
        ("frontend/styles.css", "Modern Responsive Stylesheet"),
        ("frontend/app.js", "Frontend Logic & Interactivity")
    ]

    all_passed = True
    for path, desc in files_to_check:
        full_path = os.path.join(os.path.dirname(__file__), "..", path)
        if not check_file(full_path, desc):
            all_passed = False

    print("\n-----------------------------------------------------------------")
    if all_passed:
        print("ALL ARCHITECTURAL COMPONENTS AND ARTIFACTS VERIFIED SUCCESSFULLY!")
    else:
        print("SOME COMPONENTS WERE NOT FOUND.")
        sys.exit(1)
    print("-----------------------------------------------------------------")

if __name__ == "__main__":
    main()

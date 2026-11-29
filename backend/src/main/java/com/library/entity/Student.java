package com.library.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false, unique = true, length = 50)
    private String rollNumber;

    @Column(nullable = false, length = 100)
    private String department;

    @Column(nullable = false, length = 50)
    private String semester;

    @Column(nullable = false)
    private int activeIssueCount = 0;

    @Column(nullable = false)
    private int maxAllowedIssues = 3;

    public Student() {}

    public Student(User user, String rollNumber, String department, String semester) {
        this.user = user;
        this.rollNumber = rollNumber;
        this.department = department;
        this.semester = semester;
        this.activeIssueCount = 0;
        this.maxAllowedIssues = 3;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public int getActiveIssueCount() { return activeIssueCount; }
    public void setActiveIssueCount(int activeIssueCount) { this.activeIssueCount = activeIssueCount; }

    public int getMaxAllowedIssues() { return maxAllowedIssues; }
    public void setMaxAllowedIssues(int maxAllowedIssues) { this.maxAllowedIssues = maxAllowedIssues; }

    public boolean canBorrow() {
        return this.activeIssueCount < this.maxAllowedIssues;
    }
}

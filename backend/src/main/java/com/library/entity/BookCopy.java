package com.library.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "book_copies")
public class BookCopy {

    public enum CopyStatus {
        AVAILABLE,
        ISSUED,
        RESERVED,
        MAINTENANCE,
        LOST
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String barcode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CopyStatus status = CopyStatus.AVAILABLE;

    @Column(length = 60)
    private String shelfLocation;

    public BookCopy() {}

    public BookCopy(String barcode, Book book, String shelfLocation) {
        this.barcode = barcode;
        this.book = book;
        this.shelfLocation = shelfLocation;
        this.status = CopyStatus.AVAILABLE;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }

    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }

    public CopyStatus getStatus() { return status; }
    public void setStatus(CopyStatus status) { this.status = status; }

    public String getShelfLocation() { return shelfLocation; }
    public void setShelfLocation(String shelfLocation) { this.shelfLocation = shelfLocation; }
}

package auca.ac.rw.library.management.dto;

import java.util.UUID;

import auca.ac.rw.library.management.model.Borrower;

public class BorrowDTO {
    private UUID borrowId;
    private String borrowDate;
    private String dueDate;
    private String returnDate;
    private Borrower.BorrowStatus status;
    private String bookTitle;
    private String userName;
    private UUID bookId;
    private UUID userId;
    private UUID cardId;

    public UUID getBookId() {
        return bookId;
    }

    public void setBookId(UUID bookId) {
        this.bookId = bookId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public UUID getCardId() {
        return cardId;
    }

    public void setCardId(UUID cardId) {
        this.cardId = cardId;
    }

    // Constructors, Getters, and Setters
    public BorrowDTO() {
    }

    public UUID getBorrowId() {
        return borrowId;
    }

    public void setBorrowId(UUID borrowId) {
        this.borrowId = borrowId;
    }

    public String getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(String borrowDate) {
        this.borrowDate = borrowDate;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(String returnDate) {
        this.returnDate = returnDate;
    }

    public Borrower.BorrowStatus getStatus() {
        return status;
    }

    public void setStatus(Borrower.BorrowStatus status) {
        this.status = status;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
}
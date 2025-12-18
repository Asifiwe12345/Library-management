package auca.ac.rw.library.management.dto;

import java.util.UUID;
import auca.ac.rw.library.management.model.Borrower.BorrowStatus;

public class BorrowRequest {
    private UUID bookId; // Added field
    private UUID borrowId;
    private String borrowDate;
    private String dueDate;
    private String returnDate;
    private BorrowStatus status;

    // Add getter/setter for bookId
    public UUID getBookId() {
        return bookId;
    }

    public void setBookId(UUID bookId) {
        this.bookId = bookId;
    }

    // Keep existing getters/setters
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

    public BorrowStatus getStatus() {
        return status;
    }

    public void setStatus(BorrowStatus status) {
        this.status = status;
    }
}
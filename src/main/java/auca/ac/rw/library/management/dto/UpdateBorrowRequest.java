package auca.ac.rw.library.management.dto;

import auca.ac.rw.library.management.model.Borrower;

public class UpdateBorrowRequest {
    private Borrower.BorrowStatus status;
    private String returnDate;

    // Getters and Setters
    public Borrower.BorrowStatus getStatus() {
        return status;
    }

    public void setStatus(Borrower.BorrowStatus status) {
        this.status = status;
    }

    public String getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(String returnDate) {
        this.returnDate = returnDate;
    }
}
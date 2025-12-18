package auca.ac.rw.library.management.dto;

import java.util.UUID;

public interface BorrowRecordProjection {
    UUID getBorrowId();

    String getBorrowDate();

    String getDueDate();

    String getReturnDate();

    String getStatus();

    String getBookTitle();

    String getUserName();
}

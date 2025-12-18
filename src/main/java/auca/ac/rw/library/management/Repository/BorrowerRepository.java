package auca.ac.rw.library.management.Repository;

import auca.ac.rw.library.management.model.Borrower;
import auca.ac.rw.library.management.model.User;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BorrowerRepository extends JpaRepository<Borrower, UUID> {

       @Query("SELECT b FROM Borrower b LEFT JOIN FETCH b.book LEFT JOIN FETCH b.user LEFT JOIN FETCH b.libraryCard")
       List<Borrower> findAllWithAssociations();

       Page<Borrower> findByUser(User user, Pageable pageable);

       List<Borrower> findByBorrowDateContainingOrDueDateContainingOrReturnDateContaining(String borrowDate,
                     String dueDate, String returnDate);

}
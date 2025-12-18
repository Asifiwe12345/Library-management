package auca.ac.rw.library.management.Service;

import auca.ac.rw.library.management.model.Borrower;
import auca.ac.rw.library.management.model.LibraryCard;
import auca.ac.rw.library.management.model.User;
import auca.ac.rw.library.management.model.Book;
import auca.ac.rw.library.management.Repository.BorrowerRepository;
import auca.ac.rw.library.management.Repository.BookRepository;
import auca.ac.rw.library.management.Repository.LibraryCardRepository;
import auca.ac.rw.library.management.Repository.UserRepository;
import auca.ac.rw.library.management.dto.BorrowDTO;
import auca.ac.rw.library.management.dto.UpdateBorrowRequest;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BorrowerService {
    private final BorrowerRepository borrowerRepository;
    private final BookRepository bookRepository;
    private final LibraryCardRepository libraryCardRepository;
    private final UserRepository userRepository;

    public BorrowerService(BorrowerRepository borrowerRepository, LibraryCardRepository libraryCardRepository,
            BookRepository bookRepository, UserRepository userRepository) {
        this.borrowerRepository = borrowerRepository;
        this.libraryCardRepository = libraryCardRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    public Borrower createBorrower(Borrower borrower) {
        Optional<Book> book = bookRepository.findById(borrower.getBookId());

        if (book.isEmpty() || book.get().getNumberOfCopies() <= 0) {
            throw new RuntimeException("Book not available for borrowing.");
        }

        book.get().setNumberOfCopies(book.get().getNumberOfCopies() - 1);
        bookRepository.save(book.get());

        borrower.setBook(book.get());
        borrower.setLibraryCard(libraryCardRepository.findById(borrower.getCardId()).orElse(null));
        borrower.setUser(userRepository.findById(borrower.getUserId()).orElse(null));

        return borrowerRepository.save(borrower);
    }

    public List<BorrowDTO> getAllBorrows() {
        List<Borrower> borrowers = borrowerRepository.findAllWithAssociations();
        return borrowers.stream().map(borrower -> {
            BorrowDTO dto = new BorrowDTO();
            dto.setBorrowId(borrower.getBorrowId());
            dto.setBorrowDate(borrower.getBorrowDate());
            dto.setDueDate(borrower.getDueDate());
            dto.setReturnDate(borrower.getReturnDate());
            dto.setStatus(borrower.getStatus());

            // Populate book details
            Book book = borrower.getBook();
            if (book != null) {
                dto.setBookTitle(book.getTitle());
                dto.setBookId(book.getBookId()); // Set bookId from Book entity
            }

            // Populate user details
            User user = borrower.getUser();
            if (user != null) {
                dto.setUserName(user.getFirstName() + " " + user.getLastName());
                dto.setUserId(user.getUserId()); // Set userId from User entity
            }

            // Populate library card ID
            LibraryCard card = borrower.getLibraryCard();
            if (card != null) {
                dto.setCardId(card.getCardId()); // Set cardId from LibraryCard entity
            }

            return dto;
        }).collect(Collectors.toList());
    }

    public Borrower updateBorrow(UUID borrowId, UpdateBorrowRequest request) {
        Borrower borrower = borrowerRepository.findById(borrowId)
                .orElseThrow(() -> new RuntimeException("Borrow record not found."));

        if (request.getStatus() != null) {
            borrower.setStatus(request.getStatus());
        }
        if (request.getReturnDate() != null) {
            borrower.setReturnDate(request.getReturnDate());
        }

        // Increment book copies if status is RETURNED
        if (borrower.getStatus() == Borrower.BorrowStatus.RETURNED) {
            Book book = borrower.getBook();
            if (book != null) {
                book.setNumberOfCopies(book.getNumberOfCopies() + 1);
                bookRepository.save(book);
            }
        }

        return borrowerRepository.save(borrower);
    }

    public Page<BorrowDTO> getBorrowsByUserEmail(String email, int page, int size) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        Page<Borrower> borrows = borrowerRepository.findByUser(user, PageRequest.of(page, size));

        return borrows.map(borrow -> {
            BorrowDTO dto = new BorrowDTO();
            dto.setBorrowId(borrow.getBorrowId());
            dto.setBookTitle(borrow.getBook().getTitle());
            dto.setBorrowDate(borrow.getBorrowDate());
            dto.setDueDate(borrow.getDueDate());
            dto.setReturnDate(borrow.getReturnDate());
            dto.setStatus(borrow.getStatus());
            return dto;
        });
    }

}
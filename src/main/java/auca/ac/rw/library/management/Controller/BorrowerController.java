package auca.ac.rw.library.management.Controller;

import auca.ac.rw.library.management.Service.BookService;
import auca.ac.rw.library.management.Service.BorrowerService;
import auca.ac.rw.library.management.dto.BorrowRequest;
import auca.ac.rw.library.management.model.Borrower;
import auca.ac.rw.library.management.model.LibraryCard;
import auca.ac.rw.library.management.model.User;
import auca.ac.rw.library.management.model.UserRole;
import auca.ac.rw.library.management.model.Book;
import auca.ac.rw.library.management.Repository.BorrowerRepository;
import auca.ac.rw.library.management.Repository.BookRepository;
import auca.ac.rw.library.management.Repository.LibraryCardRepository;
import auca.ac.rw.library.management.Repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/borrowers")
public class BorrowerController {

    private final BookService bookService;
    private final BorrowerService borrowerService;
    private final BorrowerRepository borrowerRepository;
    private final BookRepository bookRepository;
    private final LibraryCardRepository libraryCardRepository;
    private final UserRepository userRepository;

    @Autowired
    public BorrowerController(
            BookService bookService,
            BorrowerService borrowerService,
            BorrowerRepository borrowerRepository,
            BookRepository bookRepository,
            LibraryCardRepository libraryCardRepository,
            UserRepository userRepository) {
        this.bookService = bookService;
        this.borrowerService = borrowerService;
        this.borrowerRepository = borrowerRepository;
        this.bookRepository = bookRepository;
        this.libraryCardRepository = libraryCardRepository;
        this.userRepository = userRepository;
    }

    // CREATE: Borrow a Book (Direct)
    @PostMapping("/create")
    public ResponseEntity<String> borrowBook(@RequestBody Borrower borrower) {
        UUID bookId = borrower.getBookId();
        if (bookId == null) {
            return ResponseEntity.badRequest().body("Book ID is required.");
        }

        Optional<Book> optionalBook = bookRepository.findById(bookId);
        if (optionalBook.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Book not found.");
        }

        Book book = optionalBook.get();
        if (book.getNumberOfCopies() <= 0) {
            return ResponseEntity.badRequest().body("No copies available for borrowing.");
        }

        book.setNumberOfCopies(book.getNumberOfCopies() - 1);
        bookRepository.save(book);

        borrower.setBook(book);
        borrower.setLibraryCard(libraryCardRepository.findById(borrower.getCardId()).orElse(null));
        borrower.setUser(userRepository.findById(borrower.getUserId()).orElse(null));

        borrowerRepository.save(borrower);
        return ResponseEntity.ok("Book borrowed successfully!");
    }

    // READ ALL
    @GetMapping("/all")
    public ResponseEntity<List<Borrower>> getAllBorrowers() {
        return ResponseEntity.ok(borrowerRepository.findAll());
    }

    // READ BY ID

    // UPDATE
    @PutMapping("/update/{id}")
    public ResponseEntity<String> updateBorrower(@PathVariable UUID id, @RequestBody Borrower updatedBorrower) {
        Optional<Borrower> existingBorrower = borrowerRepository.findById(id);

        if (existingBorrower.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Borrower not found.");
        }

        Borrower borrower = existingBorrower.get();
        borrower.setReturnDate(updatedBorrower.getReturnDate());
        borrowerRepository.save(borrower);

        return ResponseEntity.ok("Borrower information updated successfully.");
    }

    // DELETE
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteBorrower(@PathVariable UUID id) {
        if (!borrowerRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Borrower not found.");
        }
        borrowerRepository.deleteById(id);
        return ResponseEntity.ok("Borrower record deleted successfully.");
    }

    // REQUEST BORROW (by authenticated user)
    @PostMapping("/request")
    public ResponseEntity<String> requestBook(@RequestBody BorrowRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (user.getRole() == UserRole.LIBRARIAN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Librarians cannot borrow books");
        }

        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new NoSuchElementException("Book not found"));

        // Add validation for available copies
        if (book.getNumberOfCopies() <= 0) {
            return ResponseEntity.badRequest()
                    .body("No copies available for borrowing");
        }

        LibraryCard card = libraryCardRepository.findByUserUserId(user.getUserId())
                .orElseThrow(() -> new NoSuchElementException("No active library card"));

        Borrower borrower = new Borrower();
        borrower.setBorrowDate(LocalDateTime.now().toString());
        borrower.setDueDate(LocalDateTime.now().plusWeeks(2).toString());
        borrower.setStatus(Borrower.BorrowStatus.PENDING);
        borrower.setBook(book);
        borrower.setUser(user);
        borrower.setLibraryCard(card);

        borrowerRepository.save(borrower);
        return ResponseEntity.ok("Borrow request submitted for approval");
    }

}

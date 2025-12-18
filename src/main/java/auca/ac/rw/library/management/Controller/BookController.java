package auca.ac.rw.library.management.Controller;

import auca.ac.rw.library.management.model.Book;
import auca.ac.rw.library.management.model.Shelf;
import auca.ac.rw.library.management.Repository.ShelfRepository;
import auca.ac.rw.library.management.Service.BookService;
import auca.ac.rw.library.management.dto.BookCreationRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/books")
public class BookController {

    @Autowired
    private BookService bookService;

    @Autowired
    private ShelfRepository shelfRepository;

    @PostMapping("/create")
    public ResponseEntity<?> createBook(@RequestBody BookCreationRequest request) {
        // 1. Get shelf from repository using ID from request
        Shelf shelf = shelfRepository.findById(request.getShelfId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid Shelf ID"));

        // 2. Create new Book instance and set properties
        Book book = new Book();
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setPublisher(request.getPublisher());
        book.setPublicationYear(request.getPublicationYear());
        book.setGenre(request.getGenre());
        book.setLanguage(request.getLanguage());
        book.setNumberOfCopies(request.getNumberOfCopies());
        book.setStatus(request.getStatus());

        book.setShelf(shelf);

        Book savedBook = bookService.createBook(book);
        return ResponseEntity.ok(savedBook);
    }

    @GetMapping("/{bookId}")
    public Book getBook(@PathVariable UUID bookId) {
        return bookService.getBookById(bookId);
    }

    @GetMapping
    public List<Book> getAllBooks() {
        return bookService.getAllBooks();
    }

    @PutMapping("/{bookId}")
    public Book updateBook(@PathVariable UUID bookId, @RequestBody Book updatedBook) {
        return bookService.updateBook(bookId, updatedBook);
    }

    @DeleteMapping("/{bookId}")
    public void deleteBook(@PathVariable UUID bookId) {
        bookService.deleteBook(bookId);
    }

    @GetMapping("/shelf/{shelfId}")
    public List<Book> getBooksByShelf(@PathVariable UUID shelfId) {
        return bookService.getBooksByShelf(shelfId);
    }
}
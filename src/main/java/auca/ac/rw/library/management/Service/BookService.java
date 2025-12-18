package auca.ac.rw.library.management.Service;

import auca.ac.rw.library.management.model.Book;
import auca.ac.rw.library.management.model.Shelf;
import auca.ac.rw.library.management.Repository.BookRepository;
import auca.ac.rw.library.management.Repository.ShelfRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private ShelfRepository shelfRepository;

    public Book createBook(Book book) {
        Shelf shelf = shelfRepository.findById(book.getShelf().getShelfId())
                .orElseThrow(() -> new RuntimeException("Shelf not found with id: " + book.getShelf().getShelfId()));

        book.setShelf(shelf);

        if (bookRepository.existsByIsbn(book.getIsbn())) {
            throw new RuntimeException("Book with this ISBN already exists");
        }
        return bookRepository.save(book);
    }

    public Book getBookById(UUID bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new NoSuchElementException("Book not found with ID: " + bookId));
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public Book updateBook(UUID bookId, Book updatedBook) {
        Book existingBook = bookRepository.findById(bookId)
                .orElseThrow(() -> new NoSuchElementException("Book not found with ID: " + bookId));

        // If a new shelf is provided, update the shelf
        if (updatedBook.getShelf() != null) {
            Shelf newShelf = shelfRepository.findById(updatedBook.getShelf().getShelfId())
                    .orElseThrow(() -> new NoSuchElementException(
                            "Shelf not found with ID: " + updatedBook.getShelf().getShelfId()));
            existingBook.setShelf(newShelf);
        }

        // Update other fields
        existingBook.setTitle(updatedBook.getTitle());
        existingBook.setAuthor(updatedBook.getAuthor());
        existingBook.setIsbn(updatedBook.getIsbn());
        existingBook.setPublisher(updatedBook.getPublisher());
        existingBook.setPublicationYear(updatedBook.getPublicationYear());
        existingBook.setGenre(updatedBook.getGenre());
        existingBook.setLanguage(updatedBook.getLanguage());
        existingBook.setStatus(updatedBook.getStatus());

        return bookRepository.save(existingBook);
    }

    public void deleteBook(UUID bookId) {
        if (!bookRepository.existsById(bookId)) {
            throw new NoSuchElementException("Book not found with ID: " + bookId);
        }
        bookRepository.deleteById(bookId);
    }

    public List<Book> getBooksByShelf(UUID shelfId) {
        return bookRepository.findByShelf_ShelfId(shelfId);
    }

    public void updateBookAvailability(UUID bookId, int quantityChange) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new NoSuchElementException("Book not found"));
        book.setNumberOfCopies(book.getNumberOfCopies() + quantityChange);
        bookRepository.save(book);
    }
}

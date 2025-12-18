package auca.ac.rw.library.management.Service;

import auca.ac.rw.library.management.Repository.BookRepository;
import auca.ac.rw.library.management.Repository.ShelfRepository;
import auca.ac.rw.library.management.model.Book;
import auca.ac.rw.library.management.model.Shelf;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private ShelfRepository shelfRepository;

    @InjectMocks
    private BookService bookService;

    private Book book;
    private Shelf shelf;
    private UUID shelfId;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        shelfId = UUID.randomUUID();
        shelf = new Shelf();
        shelf.setShelfId(shelfId);

        book = new Book();
        book.setTitle("Test Book");
        book.setAuthor("Author");
        book.setIsbn("123456");
        book.setShelf(shelf);
    }

    @Test
    void testCreateBook_Success() {
        when(shelfRepository.findById(shelfId)).thenReturn(Optional.of(shelf));
        when(bookRepository.existsByIsbn(book.getIsbn())).thenReturn(false);
        when(bookRepository.save(book)).thenReturn(book);

        Book createdBook = bookService.createBook(book);

        assertNotNull(createdBook);
        assertEquals("Test Book", createdBook.getTitle());
        verify(bookRepository, times(1)).save(book);
    }

    @Test
    void testCreateBook_ShelfNotFound() {
        when(shelfRepository.findById(shelfId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> bookService.createBook(book));
        assertEquals("Shelf not found with id: " + shelfId, exception.getMessage());
    }

    @Test
    void testCreateBook_DuplicateISBN() {
        when(shelfRepository.findById(shelfId)).thenReturn(Optional.of(shelf));
        when(bookRepository.existsByIsbn(book.getIsbn())).thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> bookService.createBook(book));
        assertEquals("Book with this ISBN already exists", exception.getMessage());
    }
}

package auca.ac.rw.library.management.Controller;

import auca.ac.rw.library.management.Repository.*;
import auca.ac.rw.library.management.dto.SearchResultDTO;
import auca.ac.rw.library.management.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BorrowerRepository borrowerRepository;

    @Autowired
    private LibraryCardRepository libraryCardRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private RoomsRepository roomsRepository;

    @Autowired
    private ShelfRepository shelfRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<SearchResultDTO>> search(@RequestParam String query) {
        List<SearchResultDTO> results = new ArrayList<>();

        // Search Books
        List<Book> books = bookRepository
                .findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCaseOrIsbnContaining(query, query, query);
        books.forEach(book -> results.add(new SearchResultDTO("Book", book.getTitle(), book.getBookId())));

        // Search Borrowers
        List<Borrower> borrowers = borrowerRepository
                .findByBorrowDateContainingOrDueDateContainingOrReturnDateContaining(query, query, query);
        borrowers.forEach(borrower -> results
                .add(new SearchResultDTO("Borrower", "Borrow ID: " + borrower.getBorrowId(), borrower.getBorrowId())));

        // Search Library Cards
        List<LibraryCard> libraryCards = libraryCardRepository.findByCardNumberContainingIgnoreCase(query);
        libraryCards.forEach(
                card -> results.add(new SearchResultDTO("LibraryCard", card.getCardNumber(), card.getCardId())));

        // Search Locations
        List<Location> locations = locationRepository
                .findByLocationNameContainingIgnoreCaseOrLocationCodeContainingIgnoreCase(query, query);
        locations.forEach(location -> results
                .add(new SearchResultDTO("Location", location.getLocationName(), location.getLocationId())));

        // Search Rooms
        List<Rooms> rooms = roomsRepository.findByRoomNameContainingIgnoreCase(query);
        rooms.forEach(room -> results.add(new SearchResultDTO("Room", room.getRoomName(), room.getRoomId())));

        // Search Shelves
        List<Shelf> shelves = shelfRepository.findByShelfNameContainingIgnoreCase(query);
        shelves.forEach(shelf -> results.add(new SearchResultDTO("Shelf", shelf.getShelfName(), shelf.getShelfId())));

        // Search Users
        List<User> users = userRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(query,
                        query, query);
        users.forEach(user -> results
                .add(new SearchResultDTO("User", user.getFirstName() + " " + user.getLastName(), user.getUserId())));

        return ResponseEntity.ok(results);
    }
}
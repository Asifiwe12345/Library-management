// LibraryCardController.java
package auca.ac.rw.library.management.Controller;

import auca.ac.rw.library.management.model.LibraryCard;
import auca.ac.rw.library.management.model.User;
import auca.ac.rw.library.management.Repository.UserRepository;
import auca.ac.rw.library.management.Service.LibraryCardService;
import auca.ac.rw.library.management.dto.LibraryCardRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/cards")
public class LibraryCardController {

    @Autowired
    private LibraryCardService libraryCardService;

    @Autowired
    UserRepository userRepository;

    @PostMapping
    public LibraryCard createLibraryCard(@RequestBody LibraryCardRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        LibraryCard card = new LibraryCard();
        card.setUser(user);
        card.setCardNumber(request.getCardNumber());
        card.setExpiryDate(request.getExpiryDate());
        card.setIssuedDate(request.getIssuedDate());
        card.setStatus(request.getStatus());

        return libraryCardService.createLibraryCard(card);
    }

    @GetMapping
    public List<LibraryCard> getAllLibraryCards() {
        return libraryCardService.getAllLibraryCards();
    }

    @GetMapping("/{cardId}")
    public LibraryCard getLibraryCard(@PathVariable UUID cardId) {
        return libraryCardService.getLibraryCardById(cardId);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getLibraryCardByUserId(@PathVariable UUID userId) {
        try {
            LibraryCard card = libraryCardService.getLibraryCardByUserId(userId);
            return ResponseEntity.ok(card);
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("message", "No library card found for user", "code", "CARD_NOT_FOUND"));
        }
    }

    @PutMapping("/{cardId}")
    public LibraryCard updateLibraryCard(@PathVariable UUID cardId, @RequestBody LibraryCard cardDetails) {
        return libraryCardService.updateLibraryCard(cardId, cardDetails);
    }

    @DeleteMapping("/{cardId}")
    public ResponseEntity<?> deleteLibraryCard(@PathVariable UUID cardId) {
        libraryCardService.deleteLibraryCard(cardId);
        return ResponseEntity.ok().build();
    }
}
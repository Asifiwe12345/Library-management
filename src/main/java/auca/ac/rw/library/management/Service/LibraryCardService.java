package auca.ac.rw.library.management.Service;

import auca.ac.rw.library.management.model.LibraryCard;
import auca.ac.rw.library.management.model.User;
import auca.ac.rw.library.management.Repository.LibraryCardRepository;
import auca.ac.rw.library.management.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@Transactional
public class LibraryCardService {

    private final LibraryCardRepository libraryCardRepository;
    private final UserRepository userRepository;

    @Autowired
    public LibraryCardService(
            LibraryCardRepository libraryCardRepository,
            UserRepository userRepository) {
        this.libraryCardRepository = libraryCardRepository;
        this.userRepository = userRepository;
    }

    public LibraryCard getLibraryCardById(UUID cardId) {
        return libraryCardRepository.findById(cardId)
                .orElseThrow(() -> new NoSuchElementException("Library card not found with ID: " + cardId));
    }

    public LibraryCard getLibraryCardByUserId(UUID userId) {
        return libraryCardRepository.findByUserUserId(userId)
                .orElseThrow(() -> new NoSuchElementException("No library card found for user ID: " + userId));
    }

    private void validateUserExists(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new NoSuchElementException("User not found with ID: " + userId);
        }
    }

    private void validateNoExistingCard(UUID userId) {
        if (libraryCardRepository.existsByUserUserId(userId)) {
            throw new IllegalStateException("User already has a library card");
        }
    }

    public List<LibraryCard> getAllLibraryCards() {
        return libraryCardRepository.findAll();
    }

    public LibraryCard updateLibraryCard(UUID cardId, LibraryCard cardDetails) {
        LibraryCard card = getLibraryCardById(cardId);
        card.setStatus(cardDetails.getStatus());
        card.setExpiryDate(cardDetails.getExpiryDate());
        return libraryCardRepository.save(card);
    }

    public void deleteLibraryCard(UUID cardId) {
        LibraryCard card = getLibraryCardById(cardId);
        libraryCardRepository.delete(card);
    }

    private User validateAndGetUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found with ID: " + userId));
    }

    private void validateCardHasUser(LibraryCard card) {
        if (card.getUser() == null || card.getUser().getUserId() == null) {
            throw new IllegalArgumentException("Library card must be associated with a valid user");
        }
    }

    public LibraryCard createLibraryCard(LibraryCard libraryCard) {
        validateCardHasUser(libraryCard);
        User user = validateAndGetUser(libraryCard.getUser().getUserId());
        validateNoExistingCard(user.getUserId());

        libraryCard.setUser(user);
        return libraryCardRepository.save(libraryCard);
    }
}
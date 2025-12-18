package auca.ac.rw.library.management.Repository;

import auca.ac.rw.library.management.model.LibraryCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LibraryCardRepository extends JpaRepository<LibraryCard, UUID> {
    Optional<LibraryCard> findByUserUserId(UUID userId);

    boolean existsByUserUserId(UUID userId);

    List<LibraryCard> findByCardNumberContainingIgnoreCase(String cardNumber);
}
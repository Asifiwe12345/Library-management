package auca.ac.rw.library.management.Repository;

import auca.ac.rw.library.management.model.Shelf;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ShelfRepository extends JpaRepository<Shelf, UUID> {
    @Query("SELECT s FROM Shelf s LEFT JOIN FETCH s.room")
    List<Shelf> findAllWithRooms();

    List<Shelf> findByShelfNameContainingIgnoreCase(String shelfName);
}

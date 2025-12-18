package auca.ac.rw.library.management.Repository;

import auca.ac.rw.library.management.model.Rooms;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RoomsRepository extends JpaRepository<Rooms, UUID> {
    List<Rooms> findByRoomNameContainingIgnoreCase(String roomName);
}
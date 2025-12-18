package auca.ac.rw.library.management.Service;

import auca.ac.rw.library.management.model.Shelf;
import auca.ac.rw.library.management.Repository.ShelfRepository;
import auca.ac.rw.library.management.Repository.RoomsRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ShelfService {

    @Autowired
    private ShelfRepository shelfRepository;

    @Autowired
    private RoomsRepository roomsRepository; // Ensure this repository exists

    // Save a shelf (with room validation)
    public Shelf saveShelf(Shelf shelf) {
        // Validate and attach the room if provided
        if (shelf.getRoom() != null && shelf.getRoom().getRoomId() != null) {
            UUID roomId = shelf.getRoom().getRoomId();
            shelf.setRoom(
                    roomsRepository.findById(roomId)
                            .orElseThrow(() -> new RuntimeException("Room not found with ID: " + roomId)));
        }
        return shelfRepository.save(shelf);
    }

    public Optional<Shelf> getShelfById(UUID id) {
        return shelfRepository.findById(id);
    }

    public List<Shelf> getAllShelves() {
        return shelfRepository.findAllWithRooms();
    }

    public Shelf updateShelf(UUID id, Shelf updatedShelf) {
        return shelfRepository.findById(id).map(existingShelf -> {
            existingShelf.setShelfName(updatedShelf.getShelfName());
            // Optional: Update room if provided
            if (updatedShelf.getRoom() != null && updatedShelf.getRoom().getRoomId() != null) {
                UUID roomId = updatedShelf.getRoom().getRoomId();
                existingShelf.setRoom(
                        roomsRepository.findById(roomId)
                                .orElseThrow(() -> new RuntimeException("Room not found with ID: " + roomId)));
            }
            return shelfRepository.save(existingShelf);
        }).orElseThrow(() -> new RuntimeException("Shelf not found with ID: " + id));
    }

    public void deleteShelf(UUID id) {
        if (!shelfRepository.existsById(id)) {
            throw new RuntimeException("Shelf not found with ID: " + id);
        }
        shelfRepository.deleteById(id);
    }
}
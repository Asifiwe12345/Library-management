package auca.ac.rw.library.management.Service;

import auca.ac.rw.library.management.model.Rooms;
import auca.ac.rw.library.management.Repository.RoomsRepository;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RoomsService {

    @Autowired
    private RoomsRepository roomsRepository;

    // Save a room
    public Rooms saveRoom(Rooms room) {
        return roomsRepository.save(room);
    }

    // Get all rooms
    public List<Rooms> getAllRooms() {
        return roomsRepository.findAll();
    }

    // Get room by ID
    public Rooms getRoomById(UUID roomId) {
        return roomsRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found"));
    }

    // Delete a room
    public void deleteRoom(UUID roomId) {
        roomsRepository.deleteById(roomId);
    }
}
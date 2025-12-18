package auca.ac.rw.library.management.Controller;

import auca.ac.rw.library.management.model.Rooms;
import auca.ac.rw.library.management.Service.RoomsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/rooms")
public class RoomController {

    @Autowired
    private RoomsService roomsService;

    // Create a room
    @PostMapping("/create")
    public ResponseEntity<Rooms> createRoom(@RequestBody Rooms room) {
        Rooms savedRoom = roomsService.saveRoom(room);
        return new ResponseEntity<>(savedRoom, HttpStatus.CREATED);
    }

    // Get all rooms
    @GetMapping
    public List<Rooms> getAllRooms() {
        return roomsService.getAllRooms();
    }

    // Get a room by ID
    @GetMapping("/{roomId}")
    public Rooms getRoom(@PathVariable UUID roomId) {
        return roomsService.getRoomById(roomId);
    }

    // Delete a room
    @DeleteMapping("/{roomId}")
    public void deleteRoom(@PathVariable UUID roomId) {
        roomsService.deleteRoom(roomId);
    }
}
package auca.ac.rw.library.management.Controller;

import auca.ac.rw.library.management.model.Shelf;
import auca.ac.rw.library.management.Service.ShelfService;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/shelves")
public class ShelfController {

    @Autowired
    private ShelfService shelfService;

    // Save a shelf with explicit POST path
    @PostMapping("/create")
    public ResponseEntity<Shelf> createShelf(@RequestBody Shelf shelf) {
        try {
            Shelf savedShelf = shelfService.saveShelf(shelf);
            return new ResponseEntity<>(savedShelf, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping
    public ResponseEntity<List<Shelf>> getAllShelves() {
        List<Shelf> shelves = shelfService.getAllShelves();
        return ResponseEntity.ok(shelves);
    }

    // ✅ GET shelf by ID
    @GetMapping("/{id}")
    public ResponseEntity<Shelf> getShelfById(@PathVariable UUID id) {
        return shelfService.getShelfById(id)
                .map(ResponseEntity::ok)
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // ✅ UPDATE shelf
    @PutMapping("/{id}")
    public ResponseEntity<Shelf> updateShelf(@PathVariable UUID id, @RequestBody Shelf shelf) {
        try {
            Shelf updated = shelfService.updateShelf(id, shelf);
            return new ResponseEntity<>(updated, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // ✅ DELETE shelf
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteShelf(@PathVariable UUID id) {
        try {
            shelfService.deleteShelf(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}
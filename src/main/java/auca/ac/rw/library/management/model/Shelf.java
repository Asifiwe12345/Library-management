package auca.ac.rw.library.management.model;

import jakarta.persistence.*;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
public class Shelf {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "shelf_id", updatable = false, nullable = false)
    private UUID shelfId;

    @Column(name = "shelf_name")
    private String shelfName;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "room_id")
    @JsonIgnoreProperties({ "shelves", "hibernateLazyInitializer", "handler" })
    private Rooms room;

    @OneToMany(mappedBy = "shelf", cascade = CascadeType.ALL)
    @JsonIgnoreProperties({ "shelf", "hibernateLazyInitializer", "handler" })
    private List<Book> books;

    public UUID getShelfId() {
        return shelfId;
    }

    public void setShelfId(UUID shelfId) {
        this.shelfId = shelfId;
    }

    public String getShelfName() {
        return shelfName;
    }

    public void setShelfName(String shelfName) {
        this.shelfName = shelfName;
    }

    public Rooms getRoom() {
        return room;
    }

    public void setRoom(Rooms room) {
        this.room = room;
    }

    public List<Book> getBooks() {
        return books;
    }

    public void setBooks(List<Book> books) {
        this.books = books;
    }

}
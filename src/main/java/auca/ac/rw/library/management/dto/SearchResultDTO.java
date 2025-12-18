package auca.ac.rw.library.management.dto;

import java.util.UUID;

public class SearchResultDTO {
    private String type; // e.g., "Book", "User", etc.
    private String name; // Display name for the result
    private UUID id; // Unique identifier for navigation

    public SearchResultDTO(String type, String name, UUID id) {
        this.type = type;
        this.name = name;
        this.id = id;
    }

    // Getters and Setters
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }
}
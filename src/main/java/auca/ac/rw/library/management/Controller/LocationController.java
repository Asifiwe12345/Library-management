package auca.ac.rw.library.management.Controller;

import auca.ac.rw.library.management.model.Location;
import auca.ac.rw.library.management.Service.LocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/locations")
public class LocationController {

    @Autowired
    private LocationService locationService;

    // Create a new location
    @PostMapping(value = "/create")  // Explicitly specify the endpoint path
    public Location createLocation(@RequestBody Location location) {
        return locationService.createLocation(location);
    }

    // Get a location by ID
    @GetMapping("/{locationId}")
    public Location getLocation(@PathVariable UUID locationId) {
        return locationService.getLocationById(locationId);
    }

    // Get all locations
    @GetMapping("/all")
    public List<Location> getAllLocations() {
        return locationService.getAllLocations();
    }

    // Update a location
    // @PutMapping("/{locationId}")
    // public Location updateLocation(@PathVariable UUID locationId, @RequestBody Location updatedLocation) {
    //     return locationService.updateLocation(locationId, updatedLocation);
    // }

    // Delete a location
    @DeleteMapping("/{locationId}")
    public void deleteLocation(@PathVariable UUID locationId) {
        locationService.deleteLocation(locationId);
    }
}
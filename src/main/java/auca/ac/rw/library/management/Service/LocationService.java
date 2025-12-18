package auca.ac.rw.library.management.Service;

import auca.ac.rw.library.management.model.Location;
import auca.ac.rw.library.management.Repository.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class LocationService {

    @Autowired
    private LocationRepository locationRepository;

    // Create a new location
    public Location createLocation(Location location) {
        return locationRepository.save(location);
    }

    // Get a location by ID
    public Location getLocationById(UUID locationId) {
        return locationRepository.findById(locationId)
                .orElseThrow(() -> new RuntimeException("Location not found"));
    }

    // Get all locations
    public List<Location> getAllLocations() {
        return locationRepository.findAll();
    }

    // Update a location
    //public Location updateLocation(UUID locationId, Location updatedLocation) {
        //Location existingLocation = getLocationById(locationId);
        //existingLocation.setLocationName(updatedLocation.getLocationName());
        //existingLocation.setLocationCode(updatedLocation.getLocationCode());
        //existingLocation.setLocationType(updatedLocation.getLocationType());
        //existingLocation.setParentLocation(updatedLocation.getParentLocation());
        //return locationRepository.save(existingLocation);
    //}

    // Delete a location
    public void deleteLocation(UUID locationId) {
        locationRepository.deleteById(locationId);
    }
}
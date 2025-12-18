package auca.ac.rw.library.management.Repository;

import auca.ac.rw.library.management.model.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LocationRepository extends JpaRepository<Location, UUID> {
    List<Location> findByLocationNameContainingIgnoreCaseOrLocationCodeContainingIgnoreCase(String name, String code);

}
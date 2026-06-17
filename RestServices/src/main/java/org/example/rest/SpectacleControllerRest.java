package org.example.rest;

import org.example.notification.ChatNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/mpp/spectacles")
public class SpectacleControllerRest {

    @Autowired
    private ISpectacleRepository spectacleRepository;

    //pt observer cu WebSocket
    @Autowired
    private ChatNotificationService notificationService;

    // Afisarea tuturor entitatilor
    @GetMapping
    public List<Spectacle> getAll() {
        return (List<Spectacle>) spectacleRepository.findAll();
    }

    // Cautare dupa ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return spectacleRepository.findOne(id)
                .map(s -> new ResponseEntity<>(s, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Spectacle spectacle) {
        try {
            System.out.println("Received for create: " + spectacle);

            spectacleRepository.save(spectacle);

            if (spectacle.getId() != null) {
                notificationService.dataUpdated();
                return new ResponseEntity<>(spectacle.getId(), HttpStatus.CREATED);
            }
            return new ResponseEntity<>("Failed to generate ID", HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Spectacle spectacle) {
        // Check if an ID was provided in the body, and if it mismatches the URI
        if (spectacle.getId() != null && !spectacle.getId().equals(id)) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Mismatched ID: URL id is " + id + " but body id is " + spectacle.getId());
        }

        // Ensure the entity has the correct ID assigned before saving
        spectacle.setId(id);

        if (spectacleRepository.update(spectacle).isEmpty()) {
            notificationService.dataUpdated();
            return new ResponseEntity<>(HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    // Stergere
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (spectacleRepository.delete(id)) {
            notificationService.dataUpdated();
            return new ResponseEntity<>(HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    // Filtrare dupa locatie (Camp la alegere)
    @GetMapping("/search")
    public List<Spectacle> filterByLocation(@RequestParam String location) {
        return StreamSupport.stream(spectacleRepository.findAll().spliterator(), false)
                .filter(s -> s.getLocation() != null && s.getLocation().equalsIgnoreCase(location))
                .collect(Collectors.toList());
    }
}
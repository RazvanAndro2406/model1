package org.example.ORMRepository;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ArtistRepositoryORMTest {

    @Test
    void findAllDoesNotThrow() {
        ArtistRepositoryORM repo = new ArtistRepositoryORM();
        assertDoesNotThrow(() -> {
            Iterable<Artist> all = repo.findAll();
            assertNotNull(all);
        });
    }
}


package org.example.repository;

import org.example.model.GameConfiguration;

/**
 * Repository interface for GameConfiguration entities.
 */
public interface IGameConfigurationRepository extends RepositoryWithOptional<Long, GameConfiguration> {
    // Add custom query methods if needed in the future
}


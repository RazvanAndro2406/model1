package org.example.repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.config.HibernateUtils;
import org.example.model.GameConfiguration;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.Optional;

/**
 * Hibernate-based repository for GameConfiguration entities.
 */
public class GameConfigurationRepository implements IGameConfigurationRepository {
    private static final Logger logger = LogManager.getLogger(GameConfigurationRepository.class);
    private final SessionFactory sessionFactory;

    public GameConfigurationRepository() {
        this.sessionFactory = HibernateUtils.getSessionFactory();
        logger.info("Initializing GameConfigurationRepository");
    }

    @Override
    public Optional<GameConfiguration> findOne(Long id) {
        logger.debug("Finding GameConfiguration by id: {}", id);
        try (Session session = sessionFactory.openSession()) {
            GameConfiguration config = session.get(GameConfiguration.class, id);
            return Optional.ofNullable(config);
        } catch (Exception e) {
            logger.error("Error finding GameConfiguration with id {}: {}", id, e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public Iterable<GameConfiguration> findAll() {
        logger.debug("Finding all GameConfigurations");
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM GameConfiguration", GameConfiguration.class).getResultList();
        } catch (Exception e) {
            logger.error("Error finding all GameConfigurations: {}", e.getMessage(), e);
            return java.util.Collections.emptyList();
        }
    }

    @Override
    public Optional<GameConfiguration> save(GameConfiguration entity) {
        logger.debug("Saving GameConfiguration: {}", entity);
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            session.persist(entity);
            transaction.commit();
            logger.info("GameConfiguration saved with id: {}", entity.getId());
            return Optional.of(entity);
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error saving GameConfiguration: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public boolean delete(Long id) {
        logger.debug("Deleting GameConfiguration with id: {}", id);
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            GameConfiguration config = session.get(GameConfiguration.class, id);
            if (config != null) {
                session.remove(config);
                transaction.commit();
                logger.info("GameConfiguration deleted with id: {}", id);
                return true;
            }
            logger.warn("GameConfiguration not found with id: {}", id);
            return false;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error deleting GameConfiguration with id {}: {}", id, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public Optional<GameConfiguration> update(GameConfiguration entity) {
        logger.debug("Updating GameConfiguration: {}", entity);
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            GameConfiguration merged = session.merge(entity);
            transaction.commit();
            logger.info("GameConfiguration updated with id: {}", entity.getId());
            return Optional.of(merged);
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error updating GameConfiguration: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }
}


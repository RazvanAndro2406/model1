package org.example.repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.config.HibernateUtils;
import org.example.model.GameConfigurationCell;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.Optional;

/**
 * Hibernate-based repository for GameConfigurationCell entities.
 */
public class GameConfigurationCellRepository implements IGameConfigurationCellRepository {
    private static final Logger logger = LogManager.getLogger(GameConfigurationCellRepository.class);
    private final SessionFactory sessionFactory;

    public GameConfigurationCellRepository() {
        this.sessionFactory = HibernateUtils.getSessionFactory();
        logger.info("Initializing GameConfigurationCellRepository");
    }

    @Override
    public Optional<GameConfigurationCell> findOne(Long id) {
        logger.debug("Finding GameConfigurationCell by id: {}", id);
        try (Session session = sessionFactory.openSession()) {
            GameConfigurationCell cell = session.get(GameConfigurationCell.class, id);
            return Optional.ofNullable(cell);
        } catch (Exception e) {
            logger.error("Error finding GameConfigurationCell with id {}: {}", id, e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public Iterable<GameConfigurationCell> findAll() {
        logger.debug("Finding all GameConfigurationCells");
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM GameConfigurationCell", GameConfigurationCell.class).getResultList();
        } catch (Exception e) {
            logger.error("Error finding all GameConfigurationCells: {}", e.getMessage(), e);
            return java.util.Collections.emptyList();
        }
    }

    @Override
    public Optional<GameConfigurationCell> save(GameConfigurationCell entity) {
        logger.debug("Saving GameConfigurationCell: {}", entity);
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            session.persist(entity);
            transaction.commit();
            logger.info("GameConfigurationCell saved with id: {}", entity.getId());
            return Optional.of(entity);
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error saving GameConfigurationCell: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public boolean delete(Long id) {
        logger.debug("Deleting GameConfigurationCell with id: {}", id);
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            GameConfigurationCell cell = session.get(GameConfigurationCell.class, id);
            if (cell != null) {
                session.remove(cell);
                transaction.commit();
                logger.info("GameConfigurationCell deleted with id: {}", id);
                return true;
            }
            logger.warn("GameConfigurationCell not found with id: {}", id);
            return false;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error deleting GameConfigurationCell with id {}: {}", id, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public Optional<GameConfigurationCell> update(GameConfigurationCell entity) {
        logger.debug("Updating GameConfigurationCell: {}", entity);
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            GameConfigurationCell merged = session.merge(entity);
            transaction.commit();
            logger.info("GameConfigurationCell updated with id: {}", entity.getId());
            return Optional.of(merged);
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error updating GameConfigurationCell: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }
}


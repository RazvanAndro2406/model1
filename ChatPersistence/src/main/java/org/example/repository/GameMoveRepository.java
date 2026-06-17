package org.example.repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.config.HibernateUtils;
import org.example.model.GameMove;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Hibernate-based repository for GameMove entities.
 */
public class GameMoveRepository implements IGameMoveRepository {
    private static final Logger logger = LogManager.getLogger(GameMoveRepository.class);
    private final SessionFactory sessionFactory;

    public GameMoveRepository() {
        this.sessionFactory = HibernateUtils.getSessionFactory();
        logger.info("Initializing GameMoveRepository");
    }

    @Override
    public Optional<GameMove> findOne(Long id) {
        logger.debug("Finding GameMove by id: {}", id);
        try (Session session = sessionFactory.openSession()) {
            GameMove move = session.get(GameMove.class, id);
            return Optional.ofNullable(move);
        } catch (Exception e) {
            logger.error("Error finding GameMove with id {}: {}", id, e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public Iterable<GameMove> findAll() {
        logger.debug("Finding all GameMoves");
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM GameMove", GameMove.class).getResultList();
        } catch (Exception e) {
            logger.error("Error finding all GameMoves: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    @Override
    public Optional<GameMove> save(GameMove entity) {
        logger.debug("Saving GameMove: {}", entity);
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            session.persist(entity);
            transaction.commit();
            logger.info("GameMove saved with id: {}", entity.getId());
            return Optional.of(entity);
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error saving GameMove: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public boolean delete(Long id) {
        logger.debug("Deleting GameMove with id: {}", id);
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            GameMove move = session.get(GameMove.class, id);
            if (move != null) {
                session.remove(move);
                transaction.commit();
                logger.info("GameMove deleted with id: {}", id);
                return true;
            }
            logger.warn("GameMove not found with id: {}", id);
            return false;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error deleting GameMove with id {}: {}", id, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public Optional<GameMove> update(GameMove entity) {
        logger.debug("Updating GameMove: {}", entity);
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            GameMove merged = session.merge(entity);
            transaction.commit();
            logger.info("GameMove updated with id: {}", entity.getId());
            return Optional.of(merged);
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error updating GameMove: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public List<GameMove> findMovesBySessionId(Long sessionId) {
        logger.debug("Finding moves for session id: {}", sessionId);
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                    "FROM GameMove WHERE session.id = :sessionId ORDER BY playedAt ASC",
                    GameMove.class)
                    .setParameter("sessionId", sessionId)
                    .getResultList();
        } catch (Exception e) {
            logger.error("Error finding moves for session {}: {}", sessionId, e.getMessage(), e);
            return Collections.emptyList();
        }
    }
}


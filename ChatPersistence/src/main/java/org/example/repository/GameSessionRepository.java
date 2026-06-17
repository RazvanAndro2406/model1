package org.example.repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.config.HibernateUtils;
import org.example.model.GameSession;
import org.example.model.GameStatus;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Hibernate-based repository for GameSession entities.
 */
public class GameSessionRepository implements IGameSessionRepository {
    private static final Logger logger = LogManager.getLogger(GameSessionRepository.class);
    private final SessionFactory sessionFactory;

    public GameSessionRepository() {
        this.sessionFactory = HibernateUtils.getSessionFactory();
        logger.info("Initializing GameSessionRepository");
    }

    @Override
    public Optional<GameSession> findOne(Long id) {
        logger.debug("Finding GameSession by id: {}", id);
        try (Session session = sessionFactory.openSession()) {
            GameSession gameSession = session.get(GameSession.class, id);
            return Optional.ofNullable(gameSession);
        } catch (Exception e) {
            logger.error("Error finding GameSession with id {}: {}", id, e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public Iterable<GameSession> findAll() {
        logger.debug("Finding all GameSessions");
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM GameSession", GameSession.class).getResultList();
        } catch (Exception e) {
            logger.error("Error finding all GameSessions: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    @Override
    public Optional<GameSession> save(GameSession entity) {
        logger.debug("Saving GameSession: {}", entity);
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            session.persist(entity);
            transaction.commit();
            logger.info("GameSession saved with id: {}", entity.getId());
            return Optional.of(entity);
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error saving GameSession: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public boolean delete(Long id) {
        logger.debug("Deleting GameSession with id: {}", id);
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            GameSession gameSession = session.get(GameSession.class, id);
            if (gameSession != null) {
                session.remove(gameSession);
                transaction.commit();
                logger.info("GameSession deleted with id: {}", id);
                return true;
            }
            logger.warn("GameSession not found with id: {}", id);
            return false;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error deleting GameSession with id {}: {}", id, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public Optional<GameSession> update(GameSession entity) {
        logger.debug("Updating GameSession: {}", entity);
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            GameSession merged = session.merge(entity);
            transaction.commit();
            logger.info("GameSession updated with id: {}", entity.getId());
            return Optional.of(merged);
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error updating GameSession: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public List<GameSession> findCompletedGamesByUsername(String username) {
        logger.debug("Finding completed games for username: {}", username);
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                    "FROM GameSession WHERE username = :username AND status != :inProgress ORDER BY score DESC, durationSeconds ASC",
                    GameSession.class)
                    .setParameter("username", username)
                    .setParameter("inProgress", GameStatus.IN_PROGRESS)
                    .getResultList();
        } catch (Exception e) {
            logger.error("Error finding completed games for user {}: {}", username, e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    @Override
    public GameSession findCurrentGameByUsername(String username) {
        logger.debug("Finding current (in-progress) game for username: {}", username);
        try (Session session = sessionFactory.openSession()) {
            List<GameSession> results = session.createQuery(
                    "FROM GameSession WHERE username = :username AND status = :inProgress",
                    GameSession.class)
                    .setParameter("username", username)
                    .setParameter("inProgress", GameStatus.IN_PROGRESS)
                    .getResultList();
            return results.isEmpty() ? null : results.get(0);
        } catch (Exception e) {
            logger.error("Error finding current game for user {}: {}", username, e.getMessage(), e);
            return null;
        }
    }

    @Override
    public List<GameSession> getLeaderboard() {
        logger.debug("Fetching leaderboard");
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                    "FROM GameSession WHERE status != :inProgress ORDER BY score DESC, durationSeconds ASC",
                    GameSession.class)
                    .setParameter("inProgress", GameStatus.IN_PROGRESS)
                    .getResultList();
        } catch (Exception e) {
            logger.error("Error fetching leaderboard: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }
}


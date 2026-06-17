package org.example.repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.config.JdbcUtils;
import org.example.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class UserRepository implements IUserRepository {
    private final JdbcUtils dbUtils;
    private static final Logger logger = LogManager.getLogger(UserRepository.class);

    public UserRepository(Properties props) {
        logger.info("Initializing UserRepository");
        this.dbUtils = new JdbcUtils(props);
    }

    @Override
    public User findBy(String username, String passwd) {
        String sql = "SELECT username, password FROM users WHERE username = ? AND password = ?";
        try (Connection connection = dbUtils.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            statement.setString(2, passwd);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new User(resultSet.getString("username"), resultSet.getString("password"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding user", e);
        }
        return null;
    }

    @Override
    public Iterable<User> getFriendsOf(User user) {
        List<User> friends = new ArrayList<>();
        String sql = "SELECT username, password FROM users WHERE username <> ?";
        try (Connection connection = dbUtils.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user.getId());
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    friends.add(new User(resultSet.getString("username"), resultSet.getString("password")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error loading friends", e);
        }
        return friends;
    }
}


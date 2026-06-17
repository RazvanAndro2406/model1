package org.example.config;

import org.example.model.*;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtils {

    private static SessionFactory sessionFactory;

    public static SessionFactory getSessionFactory() {
        if ((sessionFactory == null) || (sessionFactory.isClosed()))
            sessionFactory = createNewSessionFactory();
        return sessionFactory;
    }

    private static SessionFactory createNewSessionFactory() {
        try {
            // Configuration() caută automat fișierul hibernate.properties în src/main/resources
            Configuration configuration = new Configuration();
            // Game entities
            configuration.addAnnotatedClass(GameConfiguration.class);
            configuration.addAnnotatedClass(GameConfigurationCell.class);
            configuration.addAnnotatedClass(GameSession.class);
            configuration.addAnnotatedClass(GameMove.class);

            return configuration.buildSessionFactory();
        } catch (Exception e) {
            System.err.println("Error creating SessionFactory: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Could not initialize Hibernate", e);
        }
    }

    public static void closeSessionFactory() {
        if (sessionFactory != null)
            sessionFactory.close();
    }
}
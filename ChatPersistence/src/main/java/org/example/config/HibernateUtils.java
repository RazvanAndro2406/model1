package org.example.config;

import org.example.model.GameConfiguration;
import org.example.model.GameConfigurationCell;
import org.example.model.GameMove;
import org.example.model.GameSession;
import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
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
            Configuration configuration = new Configuration();

            // Adăugăm clasele
            configuration.addAnnotatedClass(GameConfiguration.class);
            configuration.addAnnotatedClass(GameConfigurationCell.class);
            configuration.addAnnotatedClass(GameSession.class);
            configuration.addAnnotatedClass(GameMove.class);
            // SECRETUL: Construim Registry-ul care "înghite" hibernate.properties
            StandardServiceRegistryBuilder builder = new StandardServiceRegistryBuilder()
                    .applySettings(configuration.getProperties());

            return configuration.buildSessionFactory(builder.build());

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
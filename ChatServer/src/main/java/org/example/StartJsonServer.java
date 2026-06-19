package org.example;

import org.example.repository.*;
import org.example.service.*;
import org.example.services.*;
import org.example.utils.AbstractServer;
import org.example.utils.ChatJsonConcurrentServer;
import org.example.utils.ServerException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.util.Properties;

public class StartJsonServer {
    private static int defaultPort=55555;
    private static Logger logger = LogManager.getLogger(StartJsonServer.class);
    public static void main(String[] args) {
        // UserRepository userRepo=new UserRepositoryMock();
        Properties serverProps=new Properties();
        try {
            serverProps.load(StartJsonServer.class.getResourceAsStream("/chatserver.properties"));
           logger.info("Server properties set. {} ", serverProps);
            //serverProps.list(System.out);
        } catch (IOException e) {
            logger.error("Cannot find chatserver.properties "+e);
            logger.debug("Looking for file in "+(new File(".")).getAbsolutePath());
            return;
        }

        IUserRepository userRepo=new UserRepository(serverProps);

        // Game repositories (ORM with Hibernate)
        IGameConfigurationRepository gameConfigRepo = new GameConfigurationRepository();
        IGameConfigurationCellRepository gameCellRepo = new GameConfigurationCellRepository();
        IGameSessionRepository gameSessionRepo = new GameSessionRepository();
        IGameMoveRepository gameMoveRepo = new GameMoveRepository();

        logger.info("Pornim Hibernate pentru generarea tabelelor...");
        org.example.config.HibernateUtils.getSessionFactory();
        logger.info("Hibernate a pornit și tabelele sunt gata!");

        IChatServices gameService = new GameServiceImpl(
                gameConfigRepo,
                gameCellRepo,
                gameSessionRepo,
                gameMoveRepo,
                userRepo
        );

        int serverPort=defaultPort;
        try {
            serverPort = Integer.parseInt(serverProps.getProperty("chat.server.port"));
        }catch (NumberFormatException nef){
            logger.error("Wrong  Port Number"+nef.getMessage());
            logger.debug("Using default port "+defaultPort);
        }
        logger.debug("Starting server on port: "+serverPort);

        AbstractServer server = new ChatJsonConcurrentServer(
                serverPort,
                gameService
        );

        try {
            server.start();
        } catch (ServerException e) {
            logger.error("Error starting the server", e);
        }
    }
}

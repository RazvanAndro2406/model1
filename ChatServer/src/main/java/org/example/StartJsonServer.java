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
        IMessageRepository messRepo=new MessageRepository(serverProps);

        ChatServicesImpl chatServerImpl = new ChatServicesImpl(userRepo, messRepo);

//        IArtistRepository artistRepo = new ArtistRepository(serverProps);
//        ISpectacleRepository spectacleRepo = new SpectacleRepository(serverProps);
//        IArtistSpectacleRepository artistSpectacleRepo = new ArtistSpectacleRepository(serverProps);

        IArtistRepository artistRepo = new ArtistRepositoryORM();
        ISpectacleRepository spectacleRepo = new SpectacleRepositoryORM();
        IArtistSpectacleRepository artistSpectacleRepo = new ArtistSpectacleRepositoryORM();

        ITicketRepository ticketRepo = new TicketRepository(serverProps);
        IBuyerRepository buyerRepo = new BuyerRepository(serverProps);
        ITicketSaleRepository ticketSaleRepo = new TicketSaleRepository(serverProps);

        // Game repositories (ORM with Hibernate)
        IGameConfigurationRepository gameConfigRepo = new GameConfigurationRepository();
        IGameConfigurationCellRepository gameCellRepo = new GameConfigurationCellRepository();
        IGameSessionRepository gameSessionRepo = new GameSessionRepository();
        IGameMoveRepository gameMoveRepo = new GameMoveRepository();

        IArtistService artistService = new ArtistServiceImpl(artistRepo);
        ISpectacleService spectacleService = new SpectacleServiceImpl(spectacleRepo);
        ITicketService ticketService = new TicketServiceImpl(ticketRepo);
        IBuyerService buyerService = new BuyerServiceImpl(buyerRepo);
        ITicketSaleService ticketSaleService = new TicketSaleServiceImpl(ticketSaleRepo, buyerRepo, spectacleRepo);
        IArtistSpectacleService artistSpectacleService = new ArtistSpectacleServiceImpl(artistSpectacleRepo);

        // Game service
        IGameService gameService = new GameServiceImpl(
                gameConfigRepo,
                gameCellRepo,
                gameSessionRepo,
                gameMoveRepo,
                userRepo,
                chatServerImpl  // Pass chatServerImpl as IChatObserver
        );

        IServicesFacade servicesFacade = new ServicesFacadeImpl(
                artistService,
                artistSpectacleService,
                buyerService,
                chatServerImpl,
                spectacleService,
                ticketSaleService,
                ticketService,
                gameService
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
                servicesFacade
        );

        try {
            server.start();
        } catch (ServerException e) {
            logger.error("Error starting the server", e);
        }
    }
}

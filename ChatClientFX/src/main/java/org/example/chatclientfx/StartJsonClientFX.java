package org.example.chatclientfx;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.chatclientfx.gui.LoginController;
import org.example.jsonprotocol.*;
import org.example.services.*;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Properties;

public class StartJsonClientFX extends Application {
    private Stage primaryStage;

    private static int defaultChatPort = 55555;
    private static String defaultServer = "localhost";

    static {
        URL configUrl = StartJsonClientFX.class.getClassLoader().getResource("log4j2-client.xml");
        if (configUrl != null) {
            System.setProperty("log4j.configurationFile", configUrl.toExternalForm());
        }
    }

    private static Logger logger = LogManager.getLogger(StartJsonClientFX.class);

    public void start(Stage primaryStage) throws Exception {
        logger.debug("In start");
        Properties clientProps = new Properties();
        try (InputStream propsStream = StartJsonClientFX.class.getResourceAsStream("/org/example/chatclientfx/resources/chatclient.properties")) {
            if (propsStream == null) {
                throw new IOException("Cannot find chatclient.properties on classpath");
            }
            clientProps.load(propsStream);
            logger.info("Client properties set {} ",clientProps);
            clientProps.list(System.out);
        } catch (IOException e) {
            logger.error("Cannot find chatclient.properties " + e);
            logger.debug("Looking for chatclient.properties in folder {}",(new File(".")).getAbsolutePath());
            return;
        }
        String serverIP = clientProps.getProperty("chat.server.host", defaultServer);
        int serverPort = defaultChatPort;

        try {
            serverPort = Integer.parseInt(clientProps.getProperty("chat.server.port"));
        } catch (NumberFormatException ex) {
            logger.error("Wrong port number " + ex.getMessage());
            logger.debug("Using default port: " + defaultChatPort);
        }
        logger.info("Using server IP " + serverIP);
        logger.info("Using server port " + serverPort);

        INetworkProtocol sharedNetwork = new ChatServicesJsonProxy(serverIP, serverPort);

        IServicesFacade facade = new SevicesFacadeJsonProxy(sharedNetwork);

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/org/example/chatclientfx/resources/login-view.fxml"));
        Parent root = loader.load();

        LoginController ctrl = loader.getController();
        ctrl.setServicesFacade(facade);

        primaryStage.setTitle("MPP chat - Login");
        primaryStage.setScene(new Scene(root, 420, 260));
        primaryStage.show();
    }

}

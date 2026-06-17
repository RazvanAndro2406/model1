package org.example.chatclientfx.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.model.User;
import org.example.services.*;

import java.io.IOException;
import javafx.application.Platform;

public class MainController implements IChatObserver {

    private static final Logger logger = LogManager.getLogger(MainController.class);

    private IServicesFacade servicesFacade;
    private User currentUser;
    private final DomainUiEventBus eventBus = new DomainUiEventBus();

    @FXML private Label welcomeLabel;
    @FXML private Button buttonArtisti;
    @FXML private Button buttonSpectacole;
    @FXML private Button buttonTickete;
    @FXML private Button buttonCumparatori;
    @FXML private Button buttonLogout;

    public void setAllServices(IServicesFacade servicesFacade,
                               User currentUser) {
        this.servicesFacade = servicesFacade;
        this.currentUser = currentUser;

        welcomeLabel.setText("Bun venit, " + currentUser.getId() + "!");
    }

    @FXML
    void handleArtisti(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/chatclientfx/resources/artisti-view.fxml"));
            AnchorPane layout = loader.load();

            ArtistiController controller = loader.getController();
            controller.setServices(servicesFacade, eventBus);

            Stage stage = new Stage();
            stage.setTitle("Gestiune Artisti");
            stage.setScene(new Scene(layout, 800, 600));
            controller.onStageReady(stage);
            controller.loadData();
            stage.show();
        } catch (IOException e) {
            logger.error("Eroare la deschiderea ferestrei Artisti", e);
            Util.showWarning("UI error", "Nu pot deschide fereastra Artisti.");
        }
    }

    @FXML
    void handleSpectacole(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/chatclientfx/resources/spectacole-view.fxml"));
            AnchorPane layout = loader.load();

            SpectacoleController controller = loader.getController();
            controller.setService(servicesFacade, eventBus);

            Stage stage = new Stage();
            stage.setTitle("Gestiune Spectacole");
            stage.setScene(new Scene(layout, 900, 650));
            controller.onStageReady(stage);
            controller.loadData();
            stage.show();
        } catch (IOException e) {
            logger.error("Eroare la deschiderea ferestrei Spectacole", e);
            Util.showWarning("UI error", "Nu pot deschide fereastra Spectacole.");
        }
    }

    @FXML
    void handleTickete(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/chatclientfx/resources/tickete-view.fxml"));
            AnchorPane layout = loader.load();

            TicketeController controller = loader.getController();
            controller.setServices(servicesFacade, eventBus);

            Stage stage = new Stage();
            stage.setTitle("Gestiune Tickete");
            stage.setScene(new Scene(layout, 900, 650));
            controller.onStageReady(stage);
            controller.loadData();
            stage.show();
        } catch (Exception e) {
            logger.error("Eroare la deschiderea ferestrei Tickete", e);
            Util.showWarning("UI error", "Nu pot deschide fereastra Tickete. Cauza: " + getRootMessage(e));
        }
    }

    @FXML
    void handleCumparatori(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/chatclientfx/resources/buyers-view.fxml"));
            AnchorPane layout = loader.load();

            BuyersController controller = loader.getController();
            controller.setServices(servicesFacade, eventBus);

            Stage stage = new Stage();
            stage.setTitle("Gestiune Cumparatori");
            stage.setScene(new Scene(layout, 980, 650));
            controller.onStageReady(stage);
            controller.loadData();
            stage.show();
        } catch (Exception e) {
            logger.error("Eroare la deschiderea ferestrei Cumparatori", e);
            Util.showWarning("UI error", "Nu pot deschide fereastra Cumparatori. Cauza: " + getRootMessage(e));
        }
    }

    @FXML
    void handleLogout(ActionEvent event) {
        logoutAndClose();
        Stage stage = (Stage) buttonLogout.getScene().getWindow();
        stage.close();
    }

    public void logoutAndClose() {
        if (servicesFacade == null || currentUser == null) {
            return;
        }

        try {
            servicesFacade.logout(currentUser, this);
        } catch (ChatException e) {
            logger.warn("Logout failed", e);
        }
    }

    @Override
    public void messageReceived(Message message) throws ChatException {
        logger.debug("Message received but no chat window is open: {}", message);
    }

    @Override
    public void friendLoggedIn(User friend) throws ChatException {
        logger.debug("Friend logged in notification: {}", friend);
    }

    @Override
    public void friendLoggedOut(User friend) throws ChatException {
        logger.debug("Friend logged out notification: {}", friend);
    }

    @Override
    public void domainDataChanged(String entityType) throws ChatException {
        logger.debug("Domain update notification: {}", entityType);
        Platform.runLater(() -> {
            String type = entityType == null ? "ALL" : entityType.toUpperCase();
            if ("ARTISTS".equals(type)) {
                eventBus.publish(DomainUiEventBus.EventType.ARTISTS_CHANGED);
            } else if ("SPECTACLES".equals(type)) {
                eventBus.publish(DomainUiEventBus.EventType.SPECTACLES_CHANGED);
            } else if ("TICKETS".equals(type)) {
                eventBus.publish(DomainUiEventBus.EventType.TICKETS_CHANGED);
            } else if ("BUYERS".equals(type)) {
                eventBus.publish(DomainUiEventBus.EventType.BUYERS_CHANGED);
            } else if ("TICKET_SALES".equals(type)) {
                eventBus.publish(DomainUiEventBus.EventType.TICKET_SALES_CHANGED);
            } else if ("ARTIST_SPECTACLES".equals(type)) {
                eventBus.publish(DomainUiEventBus.EventType.ARTIST_SPECTACLES_CHANGED);
            } else if ("CUMPARATOR_CUMPARA_BILET".equals(type)) {
                eventBus.publishMany(
                        DomainUiEventBus.EventType.TICKET_SALES_CHANGED,
                        DomainUiEventBus.EventType.SPECTACLES_CHANGED,
                        DomainUiEventBus.EventType.BUYERS_CHANGED
                );
            } else {
                eventBus.publishMany(
                        DomainUiEventBus.EventType.ARTISTS_CHANGED,
                        DomainUiEventBus.EventType.SPECTACLES_CHANGED,
                        DomainUiEventBus.EventType.TICKETS_CHANGED,
                        DomainUiEventBus.EventType.BUYERS_CHANGED,
                        DomainUiEventBus.EventType.TICKET_SALES_CHANGED,
                        DomainUiEventBus.EventType.ARTIST_SPECTACLES_CHANGED
                );
            }
        });
    }

    private String getRootMessage(Throwable throwable) {
        Throwable root = throwable;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        String message = root.getMessage();
        if (message == null || message.isBlank()) {
            return "mesaj indisponibil";
        }
        return message;
    }
}


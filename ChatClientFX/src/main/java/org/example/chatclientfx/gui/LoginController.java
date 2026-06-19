package org.example.chatclientfx.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.model.User;
import org.example.services.ChatException;
import org.example.services.IChatServices;

import java.io.IOException;

public class LoginController {
    private static final Logger logger = LogManager.getLogger(LoginController.class);

    // Folosim direct interfața de rețea, fără Facade!
    private IChatServices server;

    @FXML
    private TextField textFieldUsername;
    @FXML
    private PasswordField passwordField;

    public void setServer(IChatServices server) {
        this.server = server;
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = textFieldUsername.getText();
        String password = passwordField.getText();

        logger.info("Incercare de autentificare pentru utilizatorul: {}", username);

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            Util.showWarning("Authentication failure", "Completeaza username si parola.");
            return;
        }

        User user = new User(username, password);

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/org/example/chatclientfx/resources/main-view.fxml"));
            AnchorPane mainLayout = loader.load();

            MainController mainController = loader.getController();
            // Apelăm metoda creată de noi în MainController
            mainController.setServerAndUser(server, user);

            // Facem login pe server
            server.login(user, mainController);

            Stage mainStage = new Stage();
            mainStage.setTitle("Joc Capcane - Alias: " + user.getId());
            mainStage.setScene(new Scene(mainLayout, 850, 600)); // Dimensiunile din main-view.fxml

            // Dacă utilizatorul închide fereastra din "X", dăm logout automat
            mainStage.setOnCloseRequest(windowEvent -> {
                try {
                    server.logout(user, mainController);
                } catch (ChatException e) {
                    logger.error(e);
                }
                System.exit(0);
            });

            mainStage.show();

            Stage loginStage = (Stage) textFieldUsername.getScene().getWindow();
            loginStage.hide();

        } catch (ChatException e) {
            logger.warn("Login failed for user {}", username);
            Util.showWarning("Login Failed", e.getMessage());
        } catch (IOException e) {
            logger.error("Cannot open main chat window", e);
            Util.showWarning("UI error", "Nu pot incarca ecranul principal.");
        }
    }

    @FXML
    private void handleCancel() {
        System.exit(0);
    }
}
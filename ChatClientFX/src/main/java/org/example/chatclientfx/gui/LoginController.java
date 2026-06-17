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
import org.example.services.*;

import java.io.IOException;

public class LoginController {
    private static final Logger logger = LogManager.getLogger(LoginController.class);

    private IServicesFacade servicesFacade;

    @FXML
    private TextField textFieldUsername;
    @FXML
    private PasswordField passwordField;

    public void setServicesFacade(IServicesFacade servicesFacade) {
        this.servicesFacade = servicesFacade;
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
            mainController.setAllServices(
                    servicesFacade,
                    user
            );

            servicesFacade.login(user, mainController);

            Stage mainStage = new Stage();
            mainStage.setTitle("Meniu principal - " + user.getId());
            mainStage.setScene(new Scene(mainLayout, 600, 500));
            mainStage.setOnCloseRequest(windowEvent -> mainController.logoutAndClose());
            mainStage.show();

            Stage loginStage = (Stage) textFieldUsername.getScene().getWindow();
            loginStage.hide();
        } catch (ChatException e) {
            logger.warn("Login failed for user {}", username);
            String details = e.getMessage() == null ? "Eroare necunoscuta" : e.getMessage();
            if (details.toLowerCase().contains("nu ma pot conecta") || details.toLowerCase().contains("connect")) {
                Util.showWarning("Server indisponibil", details);
            } else {
                Util.showWarning("Authentication failure", details);
            }
        } catch (IOException e) {
            logger.error("Cannot open main chat window", e);
            Util.showWarning("UI error", "Nu pot incarca ecranul principal.");
        }
    }

    @FXML
    private void handleCancel() {
        Stage loginStage = (Stage) textFieldUsername.getScene().getWindow();
        logger.info("Closed with success!");
        loginStage.close();
    }
}

package org.horseracegame.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.horseracegame.model.GameHorsesRace;
import org.horseracegame.model.PlayerManager;

import java.io.IOException;
import java.util.Objects;



public class LoadGameController {

    PlayerManager playerManager;
    GameHorsesRace gameHorsesRace;

    @FXML
    public ImageView loadGameImage;
    @FXML
    public ComboBox<String> savedGamesComboBox;
    @FXML
    public Button loadGameButton;

    public void initialize() {
        loadGameButton.setDisable(true);
        savedGamesComboBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            loadGameButton.setDisable(newValue == null || newValue.isEmpty());
        });
    }

    public void initView() {
        initData();
        initUI();
    }

    private void initData() {
        savedGamesComboBox.getItems().addAll("Game 1", "Game 2", "Game 3");
    }

    private void initUI() {
        Image image = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/loadGameCut.jpg")));
        loadGameImage.setImage(image);
        loadGameImage.setFitWidth(400);
        loadGameImage.setPreserveRatio(true);
        loadGameImage.setSmooth(true);
    }

    public void loadGame(ActionEvent event) {
        getGameData();
        if (playerManager.isGameOver()) {
            backToTitleWithLoadedData(event);
        } else {
            goToRaceViewWithLoadedData(event);
        }
    }

    private void getGameData() {
        // TODO Lógica para sacar la información de la BBDD
        boolean isRaceActive;
        playerManager = new PlayerManager(); // TODO: Obtenemos información de PlayerManager de la BBDD
        isRaceActive = playerManager.isGameOver();
        if (isRaceActive) {
            gameHorsesRace = new GameHorsesRace(); // TODO: Obtenemos información de GameHorsesRace de la BBDD
        }
    }


    private void goToRaceViewWithLoadedData(ActionEvent event) {
        FXMLLoader raceLoader = new FXMLLoader(getClass().getResource("/org/horseracegame/RaceView.fxml"));

        BorderPane raceRoot = null;
        try {
            raceRoot = raceLoader.load();
        } catch (IOException e) {
            System.out.println("Error: "+e.getMessage());
        }

        RaceController raceController = raceLoader.getController();
        raceController.initView(playerManager, gameHorsesRace);

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

        Scene raceScene = new Scene(raceRoot);
        raceScene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/raceView-style.css")).toExternalForm());

        stage.setScene(raceScene);
        stage.show();
    }

    private void backToTitleWithLoadedData(ActionEvent event) {
        FXMLLoader welcomeViewLoader = new FXMLLoader(getClass().getResource("/org/horseracegame/WelcomeView.fxml"));
        BorderPane welcomeViewRoot = null;
        try {
            welcomeViewRoot = welcomeViewLoader.load();
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        WelcomeController welcomeController = welcomeViewLoader.getController();
        welcomeController.initView(playerManager);

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene welcomeViewScene = new Scene(welcomeViewRoot);
        welcomeViewScene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/welcomeView-style.css")).toExternalForm());
        stage.setScene(welcomeViewScene);
        stage.show();
    }
}

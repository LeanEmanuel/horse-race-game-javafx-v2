package org.horseracegame.controllers;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.horseracegame.model.PlayerManager;
import org.horseracegame.model.player.Player;
import org.horseracegame.utils.StringManagement;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;

public class WelcomeController {


    private PlayerManager playerManager;
    private boolean isGameActive;

    @FXML
    public Button loadGameButton;
    @FXML
    private Button newGameButton;
    @FXML
    private Button nextRaceButton;
    @FXML
    private VBox dynamicContentVBox;

    /**
     * WelcomeController constructor to avoid having a null PlayerManager in the attributes.
     */
    public WelcomeController() {
        this.playerManager = new PlayerManager();
        this.isGameActive = false;
    }

    /**
     * Constructor to pass down the data and game info to the controller
     * @param playerManager PlayerManager: the state of the game
     * @param isGameActive boolean: true if there is an active game, false otherwise
     */
    public WelcomeController(PlayerManager playerManager, boolean isGameActive) {
        this.playerManager = playerManager;
        this.isGameActive = isGameActive;
    }

    /**
     * Sets up the view by preparing data and updating the UI based on this data.
     * @param playerManager the PlayerManager that holds game and player information
     */
    public void initView(PlayerManager playerManager) {
        initData(playerManager);
        initUI();
    }

    /**
     * Prepares the data needed for the controller.
     * It saves the PlayerManager and checks if the game is active or over.
     * @param playerManager the PlayerManager that holds game and player information
     */
    private void initData (PlayerManager playerManager) {
        this.playerManager = playerManager;
        this.isGameActive = !playerManager.isGameOver();
    }

    /**
     * Updates the UI based on the game state.
     * Enables or disables buttons depending on if the game is active or not.
     */
    private void initUI () {
        nextRaceButton.setDisable(!isGameActive);
        newGameButton.setDisable(isGameActive);


        if (isGameActive) {
            displayRanking();
        } else {
            displayWelcomeMessage();
        }
    }

    /**
     * Displays a welcome message and an image on the user interface.
     * This method creates a welcome message for the Horse Race Game, which includes:
     * <ul>
     *     <li>A label with a welcome message.</li>
     *     <li>An image displaying an introductory picture.</li>
     * </ul>
     * Both the label and the image are added to a vertical box (VBox), which is then
     * displayed on the screen. The image is resized and the label is styled through CSS.
     * The welcome message invites the user to start a new game.
     */
    private void displayWelcomeMessage() {
        String welcomeMessage = "Welcome to the Horse Race Game!\nTo start a new game please click on the 'New Game' button";
        Label welcomeLabel = new Label(welcomeMessage);
        welcomeLabel.getStyleClass().add("welcomeLabel");

        Image image = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/welcomeImage.jpg")));
        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(350);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        VBox imageContainer = new VBox();
        imageContainer.getChildren().add(imageView);
        imageContainer.getStyleClass().add("welcomeImage");

        dynamicContentVBox.getChildren().add(welcomeLabel);
        dynamicContentVBox.getChildren().add(imageContainer);
    }

    /**
     * Displays the current ranking of players in the game.
     * <p>This method retrieves the list of players, sorts them in order of their ranking,
     * and then creates a visual display of the ranking. The ranking is displayed in a
     * vertical list where each player’s position, nickname, and bankroll are shown.</p>
     * The ranking title and each player's information are added to a VBox container.
     * The VBox will be displayed on the screen.
     * Each player's row consists of:
     * <ul>
     *     <li>Position: The player's rank in the game (starting from 1).</li>
     *     <li>Nickname: The player's username, with the first letter capitalized.</li>
     *     <li>Bankroll: The amount of money the player has in the game.</li>
     * </ul>
     * The method uses CSS to style each part of the display.
     */
    private void displayRanking() {
        ArrayList<Player> players = playerManager.getPlayers();
        Collections.sort(players);

        // Prepare and append the Ranking title
        Label rankingTitleLabel = new Label("This is the current ranking of the game state. " +
                "To start a new horse race, click on the 'Next Race' button.");
        rankingTitleLabel.getStyleClass().add("rankingTitle");
        dynamicContentVBox.getChildren().add(rankingTitleLabel);

        for (int i=0; i<players.size(); i++) {
            // Prepare the player of current iteration and prepare the row and its style class
            Player player = players.get(i);
            HBox row = new HBox();
            row.getStyleClass().add("rankingRow");

            // Prepare the info that will be displayed in the row in labels
            Label position = new Label(String.valueOf(i+1));
            Label nickname = new Label(StringManagement.capitalizeFirstLetter(player.getUserName()));
            Label bankroll = new Label(String.valueOf(player.getBankroll()));

            // Declare style classes for the labels
            position.getStyleClass().add("rankingPosition");
            nickname.getStyleClass().add("rankingNickname");
            bankroll.getStyleClass().add("rankingBankroll");

            // append the info into the row and then the row into the dynamicContentVBox
            row.getChildren().addAll(position, nickname, bankroll);
            dynamicContentVBox.getChildren().add(row);
        }
    }

    public void exitApp() {
        Platform.exit();
    }

    /**
     * Transitions to the Player Creation view, passing the PlayerManager instance to the new controller.
     *
     * <p>Steps performed by this method:
     * <ul>
     *     <li>Loads the FXML file for the Player Creation view.</li>
     *     <li>Sets up the controller and initializes it with the necessary data from PlayerManager.</li>
     *     <li>Creates a new Scene for the Player Creation view and applies the stylesheet.</li>
     *     <li>Updates the current Stage with the new Scene to display the Player Creation view.</li>
     * </ul>
     *
     * @param event The ActionEvent triggered by the UI element that calls this method.
     * @throws RuntimeException If the FXML file for the Player Creation view cannot be loaded.
     */
    public void goToPlayerCreation(ActionEvent event) {
        // Load Player Creation view
        FXMLLoader playerCreationLoader = new FXMLLoader(getClass().getResource("/org/horseracegame/PlayerCreationView.fxml"));

        BorderPane playerCreationRoot = null;
        try {
            playerCreationRoot = playerCreationLoader.load();
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        // set the controller
        PlayerCreationController playerCreationController = playerCreationLoader.getController();
        // pass the data the controller will use
        playerCreationController.initView(playerManager);
        // get the current stage
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        // Create the Player Creation scene and adds CSS
        Scene playerCreationScene = new Scene(playerCreationRoot);
        playerCreationScene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/playerCreationView-style.css")).toExternalForm());
        // put the Player Creation scene in the stage
        stage.setScene(playerCreationScene);
        stage.show();
    }

    /**
     * Transitions to the Betting View, passing the PlayerManager instance to the new controller.
     * @param event The ActionEvent triggered by the UI element that calls this method.
     * @throws RuntimeException If the FXML file for the Betting View cannot be loaded.
     */
    public void goToBettingView(ActionEvent event) {
        FXMLLoader bettingViewLoader = new FXMLLoader(getClass().getResource("/org/horseracegame/BettingView.fxml"));
        BorderPane bettingViewRoot = null;
        try {
            bettingViewRoot = bettingViewLoader.load();
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        BettingController bettingController = bettingViewLoader.getController();
        bettingController.initView(playerManager);
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene bettingViewScene = new Scene(bettingViewRoot);
        bettingViewScene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/bettingView-style.css")).toExternalForm());
        stage.setScene(bettingViewScene);
        stage.show();
    }

    public void goToLoadGame(ActionEvent event) {
        FXMLLoader loadGameViewLoader = new FXMLLoader(getClass().getResource("/org/horseracegame/LoadGameView.fxml"));
        BorderPane loadGameViewRoot = null;
        try {
            loadGameViewRoot = loadGameViewLoader.load();
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        LoadGameController loadGameController = loadGameViewLoader.getController();
        loadGameController.initView();
        Stage stage =(Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene loadGameViewScene = new Scene(loadGameViewRoot);
        loadGameViewScene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/loadGameView-style.css")).toExternalForm());
        stage.setScene(loadGameViewScene);
        stage.show();
    }

    /**
     * Opens a modal window displaying the game rules.
     *
     * <p>The rules guide players through the game's flow, including setup, betting, racing,
     * and ranking phases. The window includes a "Close" button and uses predefined CSS
     * classes for styling.</p>
     *
     * <p>The modal blocks interaction with the main application until closed.</p>
     *
     * @see Stage
     * @see VBox
     * @see StackPane
     */
    public void openGameRulesWindow() {
        final String GAME_RULES =
                """
                        \uD83D\uDC34 To start a new game, click on the 'New Game' button, where you'll set up the players.
                        
                        \uD83D\uDC34 Once the game has started, click on the 'Next Race' button to enter the betting phase.
                        
                        \uD83D\uDC34 In this phase, you will select your winning horse and decide the amount you want to bet on it, before the race begins.
                        
                        \uD83D\uDC34 The race will play automatically, but you will have controls to pause or advance the turns as needed.
                        
                        \uD83D\uDC34 In the final phase, chips will be rewarded to the winners based on their bets.
                        
                        \uD83D\uDC34 Afterward, you'll return to the main screen, where you can view the ranking and decide if you'd like to play another race.""";


        Stage gameRulesStage = new Stage();
        gameRulesStage.initModality(Modality.APPLICATION_MODAL); // Disable the origin view
        gameRulesStage.setTitle("Game Rules");

        // Label with the rules
        Label rulesLabel = new Label(GAME_RULES);
        rulesLabel.getStyleClass().add("gameRulesLabel");
        // Close button with the event configured
        Button closeButton = new Button("Close");
        closeButton.setOnAction(e -> gameRulesStage.close());
        closeButton.getStyleClass().add("gameRulesCloseButton");
        // Container of the content itself
        VBox gameRulesVBox = new VBox(10, rulesLabel, closeButton);
        gameRulesVBox.getStyleClass().add("gameRulesVBox");
        // Used to style the background
        StackPane stackPane = new StackPane();
        stackPane.getStyleClass().add("gameRulesVBoxBackground");
        stackPane.getChildren().add(gameRulesVBox);



        Scene scene = new Scene(stackPane, 600, 430);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/welcomeView-style.css")).toExternalForm());
        gameRulesStage.setScene(scene);

        gameRulesStage.setResizable(false);
        gameRulesStage.showAndWait();
    }
}

package org.horseracegame.controllers;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.horseracegame.exceptions.GameExceptions;
import org.horseracegame.model.Board;
import org.horseracegame.model.GameHorsesRace;
import org.horseracegame.model.PlayerManager;
import org.horseracegame.model.deck.Card;
import org.horseracegame.model.deck.CardSuit;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.*;


public class RaceController {

    @FXML
    public Button exitButton;
    @FXML
    private Label announcerCommentsLabel;
    @FXML
    private Label turnLabel;
    @FXML
    private Button playPauseButton;
    @FXML
    private Button skipButton;
    @FXML
    private ImageView animationForward;
    @FXML
    private ImageView animationBackward;
    @FXML
    private ImageView currentCardImage;

    @FXML
    private GridPane gridPane;
    @FXML
    private Pane pane_0_0;
    @FXML
    private Pane pane_0_1;
    @FXML
    private Pane pane_0_2;
    @FXML
    private Pane pane_0_3;
    @FXML
    private Pane pane_0_4;
    @FXML
    private Pane pane_0_5;
    @FXML
    private Pane pane_0_6;
    @FXML
    private Pane pane_0_7;
    @FXML
    private Pane pane_0_8;

    @FXML
    private Pane pane_1_0;
    @FXML
    private Pane pane_1_1;
    @FXML
    private Pane pane_1_2;
    @FXML
    private Pane pane_1_3;
    @FXML
    private Pane pane_1_4;
    @FXML
    private Pane pane_1_5;
    @FXML
    private Pane pane_1_6;
    @FXML
    private Pane pane_1_7;
    @FXML
    private Pane pane_1_8;

    @FXML
    private Pane pane_2_0;
    @FXML
    private Pane pane_2_1;
    @FXML
    private Pane pane_2_2;
    @FXML
    private Pane pane_2_3;
    @FXML
    private Pane pane_2_4;
    @FXML
    private Pane pane_2_5;
    @FXML
    private Pane pane_2_6;
    @FXML
    private Pane pane_2_7;
    @FXML
    private Pane pane_2_8;

    @FXML
    private Pane pane_3_0;
    @FXML
    private Pane pane_3_1;
    @FXML
    private Pane pane_3_2;
    @FXML
    private Pane pane_3_3;
    @FXML
    private Pane pane_3_4;
    @FXML
    private Pane pane_3_5;
    @FXML
    private Pane pane_3_6;
    @FXML
    private Pane pane_3_7;
    @FXML
    private Pane pane_3_8;


    private Timeline timeline;
    private PlayerManager playerManager;
    private GameHorsesRace gameHorsesRace;
    private Board board;
    private boolean movesForward;
    private boolean isPlaying = true; //Estado del botón Play/Pause


    /**
     * Sets the player model data for use in the view.
     *
     * @param playerManager The PlayerManager instance containing the model data.
     */
    public void initView(PlayerManager playerManager) {
        this.playerManager = playerManager;

        gameHorsesRace = new GameHorsesRace();
        gameHorsesRace.prepareInitialDeck();
        gameHorsesRace.getReady();

        board = gameHorsesRace.getBoard();
        initializeBoardView();
        enableControlButtons();
        playRace();
    }

    public void initView(PlayerManager playerManager, GameHorsesRace gameHorsesRace) {
        // TODO Aquí os entran los datos de una partida cargada con una carrera a medias
    }


    /**
     * Initializes the board view by placing horse cards in their starting positions.
     * This method iterates over the 2D board array and assigns images of the cards
     * to the corresponding panes in the GridPane.
     */
    private void initializeBoardView() {
        Card[][] boardArray = board.getBoard();

        for (int row = 0; row < boardArray.length; row++) {
            for (int col = 0; col < boardArray[row].length; col++) {

                Pane pane = getPaneById(row, col);

                if (pane != null) {
                    pane.getChildren().clear();
                    Card card = boardArray[row][col];
                    if (card != null) {
                        ImageView cardImage = new ImageView(Objects.requireNonNull(getClass().getResource(card.getImagePath())).toExternalForm());
                        cardImage.setFitHeight(90.0);
                        cardImage.setFitWidth(56.0);

                        // Vincula la posición X y Y para centrar la imagen
                        cardImage.layoutXProperty().bind(pane.widthProperty().subtract(cardImage.fitWidthProperty()).divide(2));
                        cardImage.layoutYProperty().bind(pane.heightProperty().subtract(cardImage.fitHeightProperty()).divide(2));
                        pane.getChildren().add(cardImage);
                    }
                }
            }
        }
    }


    /**
     * Starts the horse race by initializing a timeline that calls the {@code playTurn()} method
     * every 2 seconds, simulating the progression of the game.
     */
    public void playRace() {
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> playTurn()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
        playPauseButton.setText("Pause");
        isPlaying = true;
    }


    /**
     * Simulates a single turn of the horse race. This method updates the game state and the user interface by:
     * <ul>
     *     <li>Executing the turn logic provided by the game controller.</li>
     *     <li>Displaying the card drawn for the turn in the UI.</li>
     *     <li>Animating the directional arrow to indicate the movement direction (forward or backward).</li>
     *     <li>Refreshing the board to reflect updated positions of the horses.</li>
     *     <li>Updating the turn label and announcer comments with the latest information.</li>
     *     <li>Checking if a horse has won and transitioning to the next view if the race is over.</li>
     * </ul>
     * <p>
     * If the deck is empty during the turn, the method stops the timeline and logs an error message.
     * Additionally, animations and UI updates are synchronized with the game logic to ensure smooth transitions.
     * </p>
     * <p>
     * This method also disables control buttons and transitions to the winner screen when a winner is found.
     * </p>
     */
    private void playTurn() {
        try {
            //Turn logic
            turnLabel.setText("Turn: " + gameHorsesRace.getCurrentTurn());

            movesForward = gameHorsesRace.takeTurn();
            Card drawnCard = gameHorsesRace.getLastDrawnCard();
            playAnimation(movesForward);

            //Update displayed card
            currentCardImage.setImage(new Image(Objects.requireNonNull(getClass().getResource(drawnCard.getImagePath())).toExternalForm()));


            // Generate and update announcer comments
            boolean isInFirstPosition = isHorseInFirstPosition(drawnCard, board);
            String announcerComment = narrateTurnResult(movesForward, isInFirstPosition).toString();
            announcerCommentsLabel.setText(announcerComment);

            //Refresh the board
            initializeBoardView();

            //Check for a winner
            Card winner = gameHorsesRace.getWinner();
            if (winner != null) {
                timeline.stop();
                disableControlButtons();
                goToFinishRace(winner);
            }
        } catch (GameExceptions.DeckEmptyException e) {
            showDeckEmptyAlert();
            //System.err.println("Error: " + e.getMessage());
            timeline.stop();
        }
    }


    /**
     * Displays an alert informing the user that the deck is empty and a new one is being prepared.
     * <p>
     * Pauses the game timeline while the alert is displayed and resumes it automatically
     * when the alert is closed. Runs on the JavaFX Application Thread.
     * </p>
     */
    public void showDeckEmptyAlert() {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Deck Empty");
            alert.setHeaderText("No more cards in the deck");
            alert.setContentText("A new deck will be prepared to continue the race");

            //Añadir evento para reanudar el juego al cerrar el alert
            alert.setOnHidden(event -> {
                timeline.play();
            });
            alert.showAndWait();
        });
    }


    /**
     * Disables the control buttons, including the Skip and Play/Pause buttons, to prevent user interaction.
     * <p>
     * This method is typically used during critical transitions, such as when a winner is determined
     * or when animations are running that should not be interrupted.
     * </p>
     */
    private void disableControlButtons() {
        skipButton.setDisable(true);
        playPauseButton.setDisable(true);
    }


    /**
     * Enables the control buttons, including the Skip and Play/Pause buttons, to allow user interaction.
     * <p>
     * This method is used to re-enable user control after transitions or animations are complete,
     * ensuring the user can continue interacting with the game.
     * </p>
     */
    private void enableControlButtons() {
        skipButton.setDisable(false);
        playPauseButton.setDisable(false);
    }


    /**
     * Plays an animation for a directional arrow (forward or backward).
     * <p>
     * The animation consists of sequentially displaying a series of images (frames) to simulate motion.
     * The animation direction is determined by the {@code isForward} parameter.
     * If the animation is backward, the order of frames is reversed.
     * </p>
     *
     * @param isForward {@code true} for forward animation, {@code false} for backward animation.
     */
    private void playAnimation(boolean isForward) {
        //Define the base path for the animation frames based on the direction
        String basePath = isForward ? "/images/arrows/forward_frame_" : "/images/arrows/backward_frame_";
        int totalFrames = 8; //Número de frames

        //Load the images into a list
        List<Image> frames = new ArrayList<>();
        for (int i = 1; i <= totalFrames; i++) {
            String imagePath = basePath + i + ".png";
            frames.add(new Image(Objects.requireNonNull(getClass().getResource(imagePath)).toExternalForm()));
        }

        //If the animation is backward, reverse the order of the frames
        if (!isForward) {
            Collections.reverse(frames);
        }

        //Select the appropriate ImageView for the animation
        ImageView targetImageView = isForward ? animationForward : animationBackward;

        // Create a Timeline to manage the animation sequence
        Timeline animationTimeline = new Timeline();
        for (int i = 0; i < frames.size(); i++) {
            int frameIndex = i;
            animationTimeline.getKeyFrames().add(new KeyFrame(
                    Duration.millis(100 * i), //Cambiar delay animación de las flechas
                    event -> targetImageView.setImage(frames.get(frameIndex))
            ));
        }

        //Configure the animation settings
        animationTimeline.setCycleCount(1); // Ejecutar una vez
        animationTimeline.setOnFinished(event -> targetImageView.setImage(null)); // Limpiar al finalizar
        animationTimeline.play();
    }
    /**
     * Handles the Skip button press event.
     * <p>
     * This method allows the user to skip the current turn and immediately play the next turn.
     * If the timeline (automatic progression) is running, it pauses the timeline to ensure the skip action
     * executes immediately without delay. The Play/Pause button's label is updated to "Play" to reflect the
     * paused state.
     * </p>
     * <p>
     * After handling the skip logic, it triggers {@code playTurn()} to simulate the next turn of the race.
     * </p>
     */
    @FXML
    private void onSkipButtonPressed() {
        if (timeline != null && timeline.getStatus() == Timeline.Status.RUNNING) {
            timeline.pause(); //Pausar la animación automática
        }
        playPauseButton.setText("Play");
        playTurn();
    }


    /**
     * Handles the Play/Pause button press event.
     * <p>
     * Toggles the state of the automatic timeline (auto-play functionality) based on the current state:
     * <ul>
     *     <li>If the game is playing, the timeline is paused, and the button label is updated to "Play".</li>
     *     <li>If the game is paused, the timeline resumes, and the button label is updated to "Pause".</li>
     * </ul>
     * This allows the user to switch between automatic and manual progression of the game.
     * </p>
     */
    @FXML
    private void onPlayPauseButtonPressed() {
        if (timeline.getStatus() == Timeline.Status.RUNNING) {
            timeline.pause();
            playPauseButton.setText("Play");
            isPlaying = false;
        } else {
            timeline.play();
            playPauseButton.setText("Pause");
            isPlaying = true;
        }
    }

    /**
     * Retrieves the Pane object corresponding to a specific row and column
     * in the GridPane using its fx:id.
     *
     * <p>This method constructs the fx:id based on the row and column indices,
     * and uses reflection to access the corresponding field in the controller.
     *
     * @param row The row index of the Pane.
     * @param col The column index of the Pane.
     * @return The Pane object if found, or null if no Pane matches the given indices.
     */
    private Pane getPaneById(int row, int col) {
        try {
            String paneId = "pane_" + row + "_" + col;
            Field field = this.getClass().getDeclaredField(paneId);
            field.setAccessible(true);
            return (Pane) field.get(this);
        } catch (Exception e) {
            System.out.println("Error al obtener el Pane con id: pane_" + row + "_" + col);
            return null;
        }
    }


    /**
     * Checks if the horse corresponding to the given card is in the first position of the board.
     * <p>
     * This method verifies whether the card with the same suit as the drawn card is positioned
     * in the first column of the board. It iterates through the rows of the board and checks if
     * any card in the first column matches the suit of the drawn card.
     * </p>
     *
     * @param drawnCard The {@code Card} representing the horse whose position is being checked.
     * @param board     The {@code Board} containing the current state of the game.
     * @return {@code true} if the horse with the same suit as the drawn card is in the first column;
     * {@code false} otherwise.
     */
    private boolean isHorseInFirstPosition(Card drawnCard, Board board) {
        CardSuit suit = drawnCard.getSuit();
        Card[][] boardArray = board.getBoard();

        // checks if there is a card with the same suit in the first column
        for (Card[] cards : boardArray) {
            if (cards[0] != null && cards[0].getSuit() == suit) {
                return true;  // the horse of the same suit as the last drawn card is in the first position
            }
        }
        return false;  // the horse is not in the first position
    }


    /**
     * Generates the narration for the horse's movement during a turn based on its direction
     * and position on the board.
     * <p>
     * This method decides the appropriate narration depending on whether the horse moves forward
     * or backward. If the horse moves backward, it further checks if the horse is in the first position
     * to provide a specific message. The narration is built using helper methods for each scenario.
     * </p>
     *
     * @param movesForward      {@code true} if the horse is moving forward; {@code false} if moving backward.
     * @param isInFirstPosition {@code true} if the horse is in the first position when moving backward.
     * @return A {@code StringBuilder} containing the narration of the horse's movement.
     */
    private StringBuilder narrateTurnResult(boolean movesForward, boolean isInFirstPosition) {
        StringBuilder narration = new StringBuilder();

        if (movesForward) {
            narration.append(forwardNormal());
        } else {
            if (isInFirstPosition) {
                narration.append(backwardsFromFirstPosition());
            } else {
                narration.append(backwardsNormal());
            }
        }
        return narration;
    }


    /**
     * Generates a random narration for a horse's forward movement.
     * <p>
     * This method selects a random phrase from a predefined list of possible narrations
     * to describe the horse advancing forward on the board.
     * </p>
     *
     * @return A {@code StringBuilder} containing a randomly selected narration about the horse's forward movement.
     */
    private StringBuilder forwardNormal() {
        String[] phrases = {
                "The horse moves steadily forward.",
                "With determination, the horse advances.",
                "The horse continues its journey, moving forward.",
                "A smooth stride forward for the horse.",
                "The horse picks up speed as it moves ahead."
        };
        Random random = new Random();
        int index = random.nextInt(phrases.length);
        return new StringBuilder(phrases[index]);
    }


    private StringBuilder backwardsFromFirstPosition() {
        String[] phrases = {
                "The horse is at the starting line and cannot move backward.",
                "The horse tries to move backward but remains at the first position.",
                "The horse cannot retreat from the first position; it stays put.",
                "The horse attempts to go backward, but it's already at the beginning of the track.",
                "The horse realizes it can't move backward from the first position."
        };
        Random random = new Random();
        int index = random.nextInt(phrases.length);
        return new StringBuilder(phrases[index]);
    }


    /**
     * Generates a random narration for a horse's attempt to move backward from the first position.
     * <p>
     * This method selects a random phrase from a predefined list to describe the situation
     * where a horse tries to retreat but is already at the starting line, unable to move further back.
     * </p>
     *
     * @return A {@code StringBuilder} containing a randomly selected narration about the horse's inability to move backward.
     */
    private StringBuilder backwardsNormal() {
        String[] phrases = {
                "The horse gallops backward, making strategic moves.",
                "The horse takes a step back, reassessing its position.",
                "With a swift retreat, the horse moves back on the track.",
                "The horse gracefully backs away, looking for a better angle.",
                "In a tactical maneuver, the horse retreats to gain an advantage."
        };
        Random random = new Random();
        int index = random.nextInt(phrases.length);
        return new StringBuilder(phrases[index]);
    }


    /**
     * Navigates to the "Finish Race" view, displaying the results of the horse race.
     * <p>
     * This method transitions the application to the FinishRaceView.fxml view, which
     * displays the race results, including the winner card and other relevant details.
     * The method sets up the new controller with the necessary data (e.g., player manager and winner card).
     * </p>
     *
     * @param winnerCard The {@code Card} representing the winning horse.
     */
    public void goToFinishRace(Card winnerCard) {
        // Load Player Creation view
        FXMLLoader finishRaceLoader = new FXMLLoader(getClass().getResource("/org/horseracegame/FinishRaceView.fxml"));

        BorderPane finishRaceRoot = null;
        try {
            finishRaceRoot = finishRaceLoader.load();
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        // set the controller
        FinishRaceController finishRaceController = finishRaceLoader.getController();
        // pass the data the controller will use
        finishRaceController.initView(playerManager, winnerCard);
        // get the current stage
        Stage stage = (Stage) turnLabel.getScene().getWindow();
        // Create the Player Creation scene and adds CSS
        Scene finishRaceScene = new Scene(finishRaceRoot);
        finishRaceScene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/finishRaceView-style.css")).toExternalForm());
        // put the Player Creation scene in the stage
        stage.setScene(finishRaceScene);
        stage.show();
    }

    public void backToWelcomeView(ActionEvent event) {
        FXMLLoader welcomeViewLoader = new FXMLLoader(getClass().getResource("/org/horseracegame/WelcomeView.fxml"));
        BorderPane welcomeViewRoot = null;
        try {
            welcomeViewRoot = welcomeViewLoader.load();
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        WelcomeController welcomeController = welcomeViewLoader.getController();
        welcomeController.initView(new PlayerManager()); // Back to WelcomeView with an unsetted game.

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene welcomeViewScene = new Scene(welcomeViewRoot);
        welcomeViewScene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/welcomeView-style.css")).toExternalForm());
        stage.setScene(welcomeViewScene);
        stage.show();
    }
}

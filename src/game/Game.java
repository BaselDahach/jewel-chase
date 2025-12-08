package game;

import game.entities.AI;
import game.entities.Direction;
import game.entities.Entity;
import game.level.*;
import game.entities.Player;
import game.engine.Coord;
import game.engine.Renderer;
import game.engine.SoundPlayer;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.Event;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Pane;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.text.Text;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.scene.input.KeyEvent;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Objects;

/**
 * Class to run instances of level and handle profiles / having a main menu.
 */
public class Game {

    private static final int TILE_SIZE = 80;
    private static final int TOP_BAR_HEIGHT = 120;
    private static final int PADDING = 10;
    private static final int TICK = 1000;
    private static final int POPUP_VBOX = 20;
    private static final int POPUP_INSET = 50;
    private static final int POPUP_WIDTH = 450;
    private static final int POPUP_HEIGHT = 500;
    public static final int VBOX_SPACING = 5;
    public static final int ANIMATION_TIME = 16;

    private final Stage stage;
    private Canvas canvas;
    private Level level;
    private final int currentLevelNumber;
    private Label scoreLabel;
    private Label timeLabel;
    private Label levelLabel;
    private Label profileLabel;
    private final SaveProfile profile;
    private final int profileNum;
    private final Main mainMenu;
    private String saveFilePath = null;
    private Player player;
    private Timeline tickTimeline;
    private Timeline animationTimeline;
    private final Renderer renderer;
    private final SoundPlayer sound;
    private ImageView muteButton;

    /**
     * Constructor for the Game class.
     * @param stage Stage of the game
     * @param profile Any save states
     * @param profileNum Saved profile number
     * @param mainMenu Main menu screen
     * @param currentLevelNumber Current instance of level running
     */
    public Game(Stage stage, SaveProfile profile, int profileNum,
                Main mainMenu, int currentLevelNumber) {
        this.stage = stage;
        this.profile = profile;
        this.profileNum = profileNum;
        this.mainMenu = mainMenu;
        this.currentLevelNumber = currentLevelNumber;
        this.renderer = new Renderer(TILE_SIZE);
        this.sound = SoundPlayer.getInstance();
    }

    /**
     * Starts the level on buton press.
     * @throws FileNotFoundException If file not found, don't crash
     */
    public void start() throws FileNotFoundException {
        if (saveFilePath != null) {
            level = LevelLoader.loadFromSave(saveFilePath);
        } else {
            level = new Level("levels/level" + currentLevelNumber
                    + ".txt");
        }

        for (Entity entity : level.getEntities()) {
            if (entity instanceof Player) {
                player = (Player) entity;
            }
        }

        Pane root = buildGUI();

        int windowWidth = level.getWidth() * TILE_SIZE;
        int windowHeight = level.getHeight() * TILE_SIZE + TOP_BAR_HEIGHT;

        Scene scene = new Scene(root, windowWidth, windowHeight);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().
                getResource("/assets/styles/jewelchase.css")).
                toExternalForm());
        scene.setFill(javafx.scene.paint.Color.BLACK);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::processKeyEvent);

        renderer.drawGame(canvas, level);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();

        sound.playLevelTheme(currentLevelNumber);
    }

    /**
     * On a specific key press, case statement to do an action.
     * @param event Key press event
     */
    public void processKeyEvent(KeyEvent event) {
        int directionX = 0;
        int directionY = 0;

        switch (event.getCode()) {
            case RIGHT:
                player.setCurrentDirection(Direction.RIGHT);
                directionX = 1;
                break;
            case LEFT:
                player.setCurrentDirection(Direction.LEFT);
                directionX = -1;
                break;
            case UP:
                player.setCurrentDirection(Direction.UP);
                directionY = -1;
                break;
            case DOWN:
                player.setCurrentDirection(Direction.DOWN);
                directionY = 1;
                break;
            case ESCAPE:
                showPauseMenu();
                break;
            default:
                return;
        }

        if (directionX != 0 || directionY != 0) {
            Coord newPosition = new Coord(
                    player.getPosition().getX() + directionX,
                    player.getPosition().getY() + directionY
            );
            level.moveGroundMover(player, newPosition);
        }

        updateUI();
        checkLevelStatus();
        event.consume();
    }

    /**
     * Builds a front-end GUI for the user to interact with.
     * @return Pane that is shown the user
     */
    private Pane buildGUI() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: black;");

        canvas = new Canvas();
        root.setCenter(canvas);

        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(PADDING));
        topBar.setStyle("-fx-background-color: black;");
        root.setTop(topBar);

        VBox leftInfo = new VBox(VBOX_SPACING);
        scoreLabel = new Label("Score: 0");
        timeLabel = new Label("Time: 0");
        scoreLabel.getStyleClass().add("game-label");
        timeLabel.getStyleClass().add("game-label");
        leftInfo.getChildren().addAll(scoreLabel, timeLabel);
        topBar.setLeft(leftInfo);

        StackPane centerInfo = new StackPane();
        centerInfo.setAlignment(Pos.CENTER);
        muteButton = createMuteButton();
        centerInfo.getChildren().add(muteButton);
        topBar.setCenter(centerInfo);

        VBox rightInfo = new VBox(VBOX_SPACING);
        rightInfo.setAlignment(Pos.CENTER_RIGHT);
        levelLabel = new Label("Level: " + currentLevelNumber);
        profileLabel = new Label("Profile: " + profile.getPlayerName());
        levelLabel.getStyleClass().add("game-label");
        profileLabel.getStyleClass().add("game-label");
        rightInfo.getChildren().addAll(profileLabel, levelLabel);
        topBar.setRight(rightInfo);

        tickTimeline = new Timeline(new KeyFrame(Duration.millis(TICK),
                _ -> tick()));
        tickTimeline.setCycleCount(Animation.INDEFINITE);
        tickTimeline.play();

        animationTimeline = new Timeline(new KeyFrame(Duration
                .millis(ANIMATION_TIME),
                _ -> animationUpdate()));
        animationTimeline.setCycleCount(Animation.INDEFINITE);
        animationTimeline.play();

        return root;
    }

    /**
     * Creates a mute button so that user can switch off music.
     * @return Mute Button
     */
    private ImageView createMuteButton() {
        return Renderer.createMuteButton(sound, () -> sound
                .playLevelTheme(currentLevelNumber));
    }

    /**
     * Updates the Interface whenever method called.
     */
    private void updateUI() {
        renderer.drawGame(canvas, level);
        scoreLabel.setText("Score: " + level.getScore());
        timeLabel.setText("Time: " + level.getTimeRemaining());
    }

    /**
     * Updates an animation whenever method called.
     */
    private void animationUpdate() {
        renderer.drawGame(canvas, level);
    }

    /**
     * Serves a tick so that entities are updated every time this method is
     * called.
     */
    public void tick() {
        level.decrementTime();

        for (int i = level.getEntities().size() - 1; i >= 0; i--) {
            Entity entity = level.getEntities().get(i);
            if (entity instanceof AI) {
                ((AI) entity).updateAI(level);
            }
        }

        updateUI();
        checkLevelStatus();
    }

    /**
     * Shows the pause menu on the escape key press.
     */
    private void showPauseMenu() {
        tickTimeline.stop();
        animationTimeline.stop();

        Stage pauseStage = new Stage();
        pauseStage.initOwner(stage);
        pauseStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        pauseStage.setOnCloseRequest(Event::consume);

        VBox menu = new VBox(POPUP_VBOX);
        menu.setAlignment(javafx.geometry.Pos.CENTER);
        menu.setPadding(new Insets(POPUP_INSET));
        menu.setStyle("-fx-background-color: black;");

        Text title = new Text("PAUSED");
        title.getStyleClass().add("title-text");

        Button resume = new Button("Resume");
        Button saveAndExit = new Button("Save & Exit");
        Button restart = new Button("Restart");
        Button mainMenuButton = new Button("Main Menu");

        setupButtonSounds(resume);
        setupButtonSounds(saveAndExit);
        setupButtonSounds(restart);
        setupButtonSounds(mainMenuButton);

        resume.setOnAction(_ -> {
            sound.playSound("menu_click");
            pauseStage.close();
            tickTimeline.play();
            animationTimeline.play();
        });

        saveAndExit.setOnAction(_ -> {
            sound.playSound("menu_click");
            pauseStage.close();
            level.saveGameState("saves/profile" + profileNum
                    + "_level" + currentLevelNumber + "_save.txt");
            returnToMainMenu();
        });

        restart.setOnAction(_ -> {
            sound.playSound("menu_click");
            pauseStage.close();
            restartLevel();
        });

        mainMenuButton.setOnAction(_ -> {
            sound.playSound("menu_click");
            pauseStage.close();
            returnToMainMenu();
        });

        menu.getChildren().addAll(title, resume, restart,
                saveAndExit, mainMenuButton);
        Scene scene = new Scene(menu, POPUP_WIDTH, POPUP_HEIGHT);
        scene.getStylesheets().add(Objects.requireNonNull(getClass()
                .getResource("/assets/styles/jewelchase.css"))
                .toExternalForm());
        scene.setFill(javafx.scene.paint.Color.BLACK);
        pauseStage.setScene(scene);
        pauseStage.showAndWait();
    }

    /**
     * Plays sound whenever an interactable button is pressed
     * @param button Button pressed by user
     */
    private void setupButtonSounds(Button button) {
        button.setOnMouseEntered(_ -> sound
                .playSound("menu_navigate"));
        button.focusedProperty().addListener((obs,
                                              wasFocused,
                                              isNowFocused) -> {
            if (isNowFocused) {
                sound.playSound("menu_navigate");
            }
        });
    }

    /**
     * Restarts the level on restart button press.
     */
    private void restartLevel() {
        try {
            tickTimeline.stop();
            animationTimeline.stop();
            Game newGame = new Game(stage, profile, profileNum,
                    mainMenu, currentLevelNumber);
            newGame.start();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    /**
     * Returns to the main menu on main menu button press.
     */
    private void returnToMainMenu() {
        try {
            mainMenu.start(stage);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Checks if the current level has been won, lost or is ongoing.
     */
    private void checkLevelStatus() {
        Boolean status = level.getLevelStatus();
        if (status == null) {
            return;
        }

        tickTimeline.stop();

        if (status) {
            String levelName = "Level" + currentLevelNumber;
            int currentScore = level.getScore();
            int previousScore = profile.getLevelScore(levelName);

            if (currentScore > previousScore) {
                profile.setLevelScore(levelName, currentScore);
            }

            if (currentLevelNumber == profile.getLastLevel()) {
                int nextLevel = profile.getLastLevel() + 1;
                File nextLevelFile = new File("levels/Level"
                        + nextLevel + ".txt");

                if (!nextLevelFile.exists()) {
                    nextLevel = 4;
                }

                profile.setLastLevel(nextLevel);
                mainMenu.saveProfile(profileNum, profile);
            } else {
                mainMenu.saveProfile(profileNum, profile);
            }
        }

        javafx.application.Platform.runLater(() -> {
            if (status) {
                showWinScreen();
            } else {
                showLoseScreen();
            }
        });
    }

    /**
     * Shows the win screen on player completing the level.
     */
    private void showWinScreen() {
        sound.playSound("level_win");

        Stage winStage = new Stage();
        winStage.initOwner(stage);
        winStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        winStage.setOnCloseRequest(Event::consume);

        VBox menu = new VBox(POPUP_VBOX);
        menu.setAlignment(javafx.geometry.Pos.CENTER);
        menu.setPadding(new Insets(POPUP_INSET));
        menu.setStyle("-fx-background-color: black;");

        Text title = new Text("COMPLETE!");
        title.getStyleClass().add("title-text");

        Button nextLevel = new Button("Next Level");
        Button mainMenuButton = new Button("Main Menu");

        setupButtonSounds(nextLevel);
        setupButtonSounds(mainMenuButton);

        deleteSaveFile();

        nextLevel.setOnAction(_ -> {
            sound.playSound("menu_click");
            winStage.close();
            loadNextLevel();
        });

        mainMenuButton.setOnAction(_ -> {
            sound.playSound("menu_click");
            winStage.close();
            returnToMainMenu();
        });

        menu.getChildren().addAll(title, nextLevel, mainMenuButton);
        Scene scene = new Scene(menu, POPUP_WIDTH, POPUP_HEIGHT);
        scene.getStylesheets().add(Objects.requireNonNull(getClass()
                .getResource("/assets/styles/jewelchase.css"))
                .toExternalForm());
        scene.setFill(javafx.scene.paint.Color.BLACK);
        winStage.setScene(scene);
        winStage.showAndWait();
    }

    /**
     * Deletes a save file when delete button pressed.
     */
    private void deleteSaveFile() {
        String saveFileName = "saves/profile" + profileNum + "_level"
                + currentLevelNumber + "_save.txt";
        File saveFile = new File(saveFileName);
        if (saveFile.exists()) {
            saveFile.delete();
        }
    }

    /**
     * Loads next level in sequential order.
     */
    private void loadNextLevel() {
        try {
            Game newGame = new Game(stage, profile, profileNum,
                    mainMenu, currentLevelNumber + 1);
            newGame.start();
        } catch (FileNotFoundException e) {
            returnToMainMenu();
        }
    }

    /**
     * Shows lose screen when player loses the level.
     */
    private void showLoseScreen() {
        sound.playSound("level_lose");

        Stage loseStage = new Stage();
        loseStage.initOwner(stage);
        loseStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        loseStage.setOnCloseRequest(Event::consume);

        VBox menu = new VBox(POPUP_VBOX);
        menu.setAlignment(javafx.geometry.Pos.CENTER);
        menu.setPadding(new Insets(POPUP_INSET));
        menu.setStyle("-fx-background-color: black;");

        Text title = new Text("GAME OVER");
        title.getStyleClass().add("title-text");

        Button restart = new Button("Restart");
        Button mainMenuButton = new Button("Main Menu");

        setupButtonSounds(restart);
        setupButtonSounds(mainMenuButton);

        restart.setOnAction(_ -> {
            sound.playSound("menu_click");
            loseStage.close();
            restartLevel();
        });

        mainMenuButton.setOnAction(_ -> {
            sound.playSound("menu_click");
            loseStage.close();
            returnToMainMenu();
        });

        menu.getChildren().addAll(title, restart, mainMenuButton);
        Scene scene = new Scene(menu, POPUP_WIDTH, POPUP_HEIGHT);
        scene.getStylesheets().add(Objects.requireNonNull(getClass()
                .getResource("/assets/styles/jewelchase.css"))
                .toExternalForm());
        scene.setFill(javafx.scene.paint.Color.BLACK);
        loseStage.setScene(scene);
        loseStage.showAndWait();
    }

    /**
     * Setter method for the FilePath.
     * @param path path of the save file
     */
    public void setSaveFilePath(String path) {
        this.saveFilePath = path;
    }
}

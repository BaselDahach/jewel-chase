package game;

import game.entities.AI;
import game.entities.Direction;
import game.entities.Entity;
import game.level.*;
import game.entities.Player;
import game.level.Colour;
import game.engine.Coord;
import game.level.Tile;
import game.engine.Renderer;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.Event;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.io.File;
import java.io.FileNotFoundException;

public class Game {

    private static final int TILE_SIZE = 80;
    private static final int TOP_BAR_HEIGHT = 120;
    private static final int PADDING = 10;
    private static final int TICK = 1000;
    private static final int POPUP_VBOX = 20;
    private static final int POPUP_INSET = 50;
    private static final int POPUP_XY = 300;

    private final Stage stage;
    private Canvas canvas;
    private boolean keyLock = false;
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
    private Image tileImage;
    private Timeline tickTimeline;
    private Renderer renderer;

    public Game(Stage stage, SaveProfile profile, int profileNum, Main mainMenu, int currentLevelNumber) {
        this.stage = stage;
        this.profile = profile;
        this.profileNum = profileNum;
        this.mainMenu = mainMenu;
        this.currentLevelNumber = currentLevelNumber;
        this.renderer = new Renderer(TILE_SIZE);
    }

    public void start() throws FileNotFoundException {
        tileImage = new Image("/assets/tile.png");
        renderer.setLevel(level);

        if (saveFilePath != null) {
            level = LevelLoader.loadFromSave(saveFilePath);
        } else {
            level = new Level("levels/level" + currentLevelNumber + ".txt");
        }

        for (Entity entity : level.getEntities()) {
            if (entity instanceof Player) {
                player = (Player) entity;
                break;
            }
        }

        Pane root = buildGUI();

        int windowWidth = level.getWidth() * TILE_SIZE;
        int windowHeight = level.getHeight() * TILE_SIZE + TOP_BAR_HEIGHT;

        Scene scene = new Scene(root, windowWidth, windowHeight);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::processKeyEvent);
        scene.addEventFilter(KeyEvent.KEY_RELEASED, this::keyReleased);

        drawGame();
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public void processKeyEvent(KeyEvent event) {
        int directionX = 0;
        int directionY = 0;

        if (!keyLock) {
            switch (event.getCode()) {
                case RIGHT:
                    player.setCurrentDirection(Direction.RIGHT);
                    directionX = 1;
                    keyLock = true;
                    break;
                case LEFT:
                    player.setCurrentDirection(Direction.LEFT);
                    directionX = -1;
                    keyLock = true;
                    break;
                case UP:
                    player.setCurrentDirection(Direction.UP);
                    directionY = -1;
                    keyLock = true;
                    break;
                case DOWN:
                    player.setCurrentDirection(Direction.DOWN);
                    directionY = 1;
                    keyLock = true;
                    break;
                case ESCAPE:
                    showPauseMenu();
                    break;
                default:
                    break;
            }
        }

        player.setImage(new Image("/assets/player/player" + player.getCurrentDirection() + ".png"));

        if (directionX != 0 || directionY != 0) {
            Coord newPosition = new Coord(
                    player.getPosition().getX() + directionX,
                    player.getPosition().getY() + directionY
            );
            level.moveGroundMover(player, newPosition);
        }

        drawGame();
        checkLevelStatus();
        event.consume();
    }

    public void keyReleased(KeyEvent event) {
        keyLock = false;
    }

    private Pane buildGUI() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #2c3e50;");
        canvas = new Canvas();
        root.setCenter(canvas);

        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(PADDING));
        topBar.setStyle("-fx-background-color: #2c3e50;");
        root.setTop(topBar);

        VBox leftInfo = new VBox(5);
        scoreLabel = new Label("Score: 0");
        timeLabel = new Label("Time: 0");
        scoreLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
        timeLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
        leftInfo.getChildren().addAll(scoreLabel, timeLabel);
        topBar.setLeft(leftInfo);

        VBox rightInfo = new VBox(5);
        rightInfo.setStyle("-fx-alignment: center-right;");
        levelLabel = new Label("Level: " + currentLevelNumber);
        profileLabel = new Label("Profile: " + profile.getPlayerName());
        levelLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
        profileLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
        rightInfo.getChildren().addAll(profileLabel, levelLabel);
        topBar.setRight(rightInfo);

        tickTimeline = new Timeline(new KeyFrame(Duration.millis(TICK), _ -> tick()));
        tickTimeline.setCycleCount(Animation.INDEFINITE);
        tickTimeline.play();

        return root;
    }

    public void drawGame() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        Tile[][] board = level.getBoard();

        canvas.setWidth(TILE_SIZE * board[0].length);
        canvas.setHeight(TILE_SIZE * board.length);

        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        gc.setFill(Color.GRAY);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Draw tiles
        for (int y = 0; y < board.length; y++) {
            for (int x = 0; x < board[y].length; x++) {
                Tile tile = board[y][x];
                Colour[] colours = tile.getColours();

                double tileW = TILE_SIZE / 2.0;
                double tileH = TILE_SIZE / 2.0;

                drawColoredTile(gc, colours[0], x * TILE_SIZE, y * TILE_SIZE, tileW, tileH);
                drawColoredTile(gc, colours[1], x * TILE_SIZE + tileW, y * TILE_SIZE, tileW, tileH);
                drawColoredTile(gc, colours[2], x * TILE_SIZE, y * TILE_SIZE + tileH, tileW, tileH);
                drawColoredTile(gc, colours[3], x * TILE_SIZE + tileW, y * TILE_SIZE + tileH, tileW, tileH);

                // Use renderer to draw items with proper scaling
                if (tile.hasItem()) {
                    renderer.renderItem(gc, tile.getItem(), x, y);
                }
            }
        }

        // Draw entities using renderer with proper scaling
        Player foundPlayer = null;
        for (Entity entity : level.getEntities()) {
            renderer.renderEntity(gc, entity);
            if (entity instanceof Player) {
                foundPlayer = (Player) entity;
            }
        }

        if (foundPlayer == null) {
            level.setLevelStatus(false);
        }

        scoreLabel.setText("Score: " + level.getScore());
        timeLabel.setText("Time: " + level.getTimeRemaining());
    }

    private void drawColoredTile(GraphicsContext gc, Colour colour, double x, double y, double width, double height) {
        gc.save();
        ColorAdjust colorAdjust = new ColorAdjust();
        colorAdjust.setHue(getColourHue(colour));
        colorAdjust.setSaturation(1.0);
        gc.setEffect(colorAdjust);
        gc.drawImage(tileImage, x, y, width, height);
        gc.restore();
    }

    private double getColourHue(Colour c) {
        return switch (c) {
            case RED -> 0.0;
            case YELLOW -> 0.333;
            case GREEN -> 0.667;
            case CYAN -> 1.0;
            case BLUE -> -0.567;
            case MAGENTA -> -0.333;
        };
    }

    public void tick() {
        level.decrementTime();

        for (int i = level.getEntities().size() - 1; i >= 0; i--) {
            Entity entity = level.getEntities().get(i);
            if (entity instanceof AI) {
                ((AI) entity).updateAI(level);
            }
        }

        drawGame();
        checkLevelStatus();
    }

    private void showPauseMenu() {
        tickTimeline.stop();

        Stage pauseStage = new Stage();
        pauseStage.initOwner(stage);
        pauseStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        pauseStage.setOnCloseRequest(Event::consume);

        VBox menu = new VBox(POPUP_VBOX);
        menu.setAlignment(javafx.geometry.Pos.CENTER);
        menu.setPadding(new Insets(POPUP_INSET));

        Label title = new Label("PAUSED");
        title.setStyle("-fx-font-size: 36px;");

        Button resume = new Button("Resume");
        Button saveAndExit = new Button("Save & Exit");
        Button restart = new Button("Restart");
        Button mainMenuButton = new Button("Main Menu");

        resume.setOnAction(_ -> {
            pauseStage.close();
            tickTimeline.play();
        });

        saveAndExit.setOnAction(_ -> {
            pauseStage.close();
            level.saveGameState("saves/profile" + profileNum + "_level" + currentLevelNumber + "_save.txt");
            returnToMainMenu();
        });

        restart.setOnAction(_ -> {
            pauseStage.close();
            restartLevel();
        });

        mainMenuButton.setOnAction(_ -> {
            pauseStage.close();
            returnToMainMenu();
        });

        menu.getChildren().addAll(title, resume, restart, saveAndExit, mainMenuButton);
        pauseStage.setScene(new Scene(menu, POPUP_XY, POPUP_XY));
        pauseStage.showAndWait();
    }

    private void restartLevel() {
        try {
            tickTimeline.stop();
            Game newGame = new Game(stage, profile, profileNum, mainMenu, currentLevelNumber);
            newGame.start();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    private void returnToMainMenu() {
        try {
            mainMenu.start(stage);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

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
                File nextLevelFile = new File("levels/Level" + nextLevel + ".txt");

                if (!nextLevelFile.exists()) {
                    nextLevel = 1;
                }

                profile.setLastLevel(nextLevel);
                mainMenu.saveProfile(profileNum, profile);
            } else {
                // Just save the updated score, don't change lastLevel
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

    private void showWinScreen() {
        Stage winStage = new Stage();
        winStage.initOwner(stage);
        winStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        winStage.setOnCloseRequest(Event::consume);

        VBox menu = new VBox(POPUP_VBOX);
        menu.setAlignment(javafx.geometry.Pos.CENTER);
        menu.setPadding(new Insets(POPUP_INSET));

        Label title = new Label("COMPLETE!");
        title.setStyle("-fx-font-size: 36px;");

        Button nextLevel = new Button("Next Level");
        Button mainMenuButton = new Button("Main Menu");

        nextLevel.setOnAction(_ -> {
            winStage.close();
            loadNextLevel();
        });

        mainMenuButton.setOnAction(_ -> {
            winStage.close();
            returnToMainMenu();
        });

        menu.getChildren().addAll(title, nextLevel, mainMenuButton);
        winStage.setScene(new Scene(menu, POPUP_XY, POPUP_XY));
        winStage.showAndWait();
    }

    private void loadNextLevel() {
        try {
            Game newGame = new Game(stage, profile, profileNum, mainMenu, currentLevelNumber + 1);
            newGame.start();
        } catch (FileNotFoundException e) {
            returnToMainMenu();
        }
    }

    private void showLoseScreen() {
        Stage loseStage = new Stage();
        loseStage.initOwner(stage);
        loseStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        loseStage.setOnCloseRequest(Event::consume);

        VBox menu = new VBox(POPUP_VBOX);
        menu.setAlignment(javafx.geometry.Pos.CENTER);
        menu.setPadding(new Insets(POPUP_INSET));

        Label title = new Label("GAME OVER");
        title.setStyle("-fx-font-size: 36px;");

        Button restart = new Button("Restart");
        Button mainMenuButton = new Button("Main Menu");

        restart.setOnAction(_ -> {
            loseStage.close();
            restartLevel();
        });

        mainMenuButton.setOnAction(_ -> {
            loseStage.close();
            returnToMainMenu();
        });

        menu.getChildren().addAll(title, restart, mainMenuButton);
        loseStage.setScene(new Scene(menu, POPUP_XY, POPUP_XY));
        loseStage.showAndWait();
    }

    public void setSaveFilePath(String path) {
        this.saveFilePath = path;
    }
}
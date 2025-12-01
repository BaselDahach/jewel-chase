package game;

import game.entities.AI;
import game.entities.Direction;
import game.entities.Entity;
import game.level.*;
import game.entities.Player;
import game.level.Colour;
import game.level.Coord;
import game.level.Tile;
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
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.io.File;
import java.io.FileNotFoundException;

/**
 * Game program that builds GUI.
 * Collaborates with level to draw and update game.
 * Based on entity and user input.
 */
public class Game {

    /** width and height of window. */
    private static final int WINDOW_WIDTH = 800;
    private static final int WINDOW_HEIGHT = 550;

    /** The width and height (in pixels) of each cell that makes up the game. */
    private static final int GRID_CELL_WIDTH = 50;
    private static final int GRID_CELL_HEIGHT = 50;

    /** Padding size for GUI. */
    private static final int PADDING = 10;
    /** spacing size. */
    private static final int SPACING = 10;

    /** The canvas and stage in the GUI. This needs to be a global variable. */
    private final Stage stage;
    private Canvas canvas;

    /** Tick length. */
    private static final int TICK = 1000;
    /** Win/loss Screen. */
    private static final int POPUP_VBOX = 20;
    /** Win/loss Screen. */
    private static final int POPUP_INSET = 50;
    /** Win/loss Screen. */
    private static final int POPUP_XY = 300;

    /** Keyboard variable. */
    private boolean keyLock = false;

    /** GAME variables. */
    private Level level;
    private Label scoreLabel;
    private Label timeLabel;
    private final SaveProfile profile;
    private final int profileNum;
    private final Main mainMenu;
    private String saveFilePath = null;

    /** Entities. */
    private Player player;

    /** Loaded images. */
    private Image tileImage;

    /** Timeline which will cause tick method to be called periodically. */
    private Timeline tickTimeline;

    /**
     * Constructor for game.
     * @param stage Level to be drawn
     * @param profile User profile selected
     * @param profileNum Profile numbering
     * @param mainMenu Main menu to return to
     */
    public Game(Stage stage, SaveProfile profile,
                int profileNum, Main mainMenu) {
        this.stage = stage;
        this.profile = profile;
        this.profileNum = profileNum;
        this.mainMenu = mainMenu;
    }

    /**
     * Starts the game.
     * @throws FileNotFoundException level file not found
     */
    public void start() throws FileNotFoundException {
        tileImage = new Image("/assets/tile.png");

        if (saveFilePath != null) {
            level = LevelLoader.loadFromSave(saveFilePath);
        } else {
            level = new Level(profile.toString());
        }

        for (Entity entity : level.getEntities()) {
            if (entity instanceof Player) {
                player = (Player) entity;
            }
        }

        Pane root = buildGUI();

        int windowWidth = level.getWidth() * GRID_CELL_WIDTH + 15;
        int windowHeight = level.getHeight() * GRID_CELL_HEIGHT + 50;

        Scene scene = new Scene(root, windowWidth, windowHeight);

        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::processKeyEvent);
        scene.addEventFilter(KeyEvent.KEY_RELEASED, this::keyReleased);

        drawGame();
        stage.setScene(scene);
        stage.show();
    }

    /**
     * process the keys being pressed by the player
     * turns it into movement logic.
     * @param event of button presses
     */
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

        player.setImage(new Image("/assets/player/player"
                + player.getCurrentDirection() + ".png"));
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


    /** Removes the keylock.
     * @param event unsure of purpose
     */
    public void keyReleased(KeyEvent event) {
        keyLock = false;
    }


    /**
     * Create the GUI.
     * @return The panel that contains the created GUI.
     */
    private Pane buildGUI() {
        // Create top-level panel that will hold all GUI nodes.
        BorderPane root = new BorderPane();

        // Create the canvas that we will draw on.
        // We store this as a global variable so other methods can access it.
        canvas = new Canvas();
        root.setCenter(canvas);

        // Create a toolbar with some nice padding and spacing
        HBox toolbar = new HBox();
        toolbar.setSpacing(SPACING);
        toolbar.setPadding(new Insets(PADDING, PADDING, PADDING, PADDING));
        root.setTop(toolbar);

        // Create the toolbar content
        scoreLabel = new Label("Score: 0");
        timeLabel = new Label("Time: 0");
        toolbar.getChildren().addAll(scoreLabel, timeLabel);

        tickTimeline = new Timeline(new KeyFrame(Duration.millis(TICK),
                _ -> tick()));
        tickTimeline.setCycleCount(Animation.INDEFINITE);
        tickTimeline.play();

        // Finally, return the border pane we built up.
        return root;
    }

    /**
     * Draw the game on the canvas.
     */
    public void drawGame() {
        // Get the Graphic Context of the canvas. This is what we draw on.
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // We multiply by the cell width and height to turn a coordinate
        // in our grid into a pixel coordinate.
        // We draw the row at y value 2.
        // Draw tiles from the Level
        Tile[][] board = level.getBoard();
        canvas.setWidth(GRID_CELL_WIDTH * board[0].length);
        canvas.setHeight(GRID_CELL_HEIGHT * board.length);

        // Clear canvas
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Set the background to gray.
        gc.setFill(Color.GRAY);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        for (int y = 0; y < board.length; y++) {
            for (int x = 0; x < board[y].length; x++) {
                Tile tile = board[y][x];
                Colour[] colours = tile.getColours();

                double tileW = GRID_CELL_WIDTH / 2.0;
                double tileH = GRID_CELL_HEIGHT / 2.0;

                // Draw each quadrant with color adjustment
                drawColoredTile(gc, colours[0], x * GRID_CELL_WIDTH,
                        y * GRID_CELL_HEIGHT, tileW, tileH);
                drawColoredTile(gc, colours[1], x * GRID_CELL_WIDTH + tileW,
                        y * GRID_CELL_HEIGHT, tileW, tileH);
                drawColoredTile(gc, colours[2], x * GRID_CELL_WIDTH,
                        y * GRID_CELL_HEIGHT + tileH, tileW, tileH);
                drawColoredTile(gc, colours[3], x * GRID_CELL_WIDTH + tileW,
                        y * GRID_CELL_HEIGHT + tileH, tileW, tileH);

                if (tile.hasItem()) {
                    gc.drawImage(tile.getItem().getIcon(),
                            x * GRID_CELL_WIDTH,
                            y * GRID_CELL_HEIGHT,
                            GRID_CELL_WIDTH,
                            GRID_CELL_HEIGHT);
                }
            }
        }

        // Draw player at current location
        Player player = null;
        for (Entity entity : level.getEntities()) {
            entity.draw(gc, GRID_CELL_WIDTH, GRID_CELL_HEIGHT);
            if (entity instanceof Player) {
                player = (Player) entity;
            }
        }

        // Check if player is still alive
        if (player == null) {
            level.setLevelStatus(false);
        }

        scoreLabel.setText("Score: " + level.getScore());
        timeLabel.setText("Time: " + level.getTimeRemaining());
    }

    /**
     * Draw a tile with color adjustment applied.
     * @param gc Canvas Graphics context
     * @param colour Colour of the tile
     * @param x X coordinate of the tile
     * @param y Y coordinate of the tile
     * @param width Tile width
     * @param height Tile height
     */
    private void drawColoredTile(GraphicsContext gc, Colour colour,
                                 double x, double y,
                                 double width, double height) {
        gc.save();

        ColorAdjust colorAdjust = new ColorAdjust();
        colorAdjust.setHue(getColourHue(colour));
        colorAdjust.setSaturation(1.0);
        gc.setEffect(colorAdjust);

        gc.drawImage(tileImage, x, y, width, height);

        gc.restore(); // (removes effect)
    }

    /**
     * Get the hue value for a color (range -1.0 to 1.0).
     * @param c The color enum
     * @return Hue value
     */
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

    /**
     * This method is called periodically by the tick timeline
     * and would for, example move, perform logic in the game,
     * this might cause the bad guys to move (by e.g., looping
     * over them all and calling their own tick method).
     */
    public void tick() {
        level.decrementTime();

        // Update all AI entities
        for (int i = level.getEntities().size() - 1; i >= 0; i--) {
            Entity entity = level.getEntities().get(i);
            if (entity instanceof AI) {
                ((AI) entity).updateAI(level);
            }
        }

        drawGame();
        checkLevelStatus();
    }

    /**
     * load the pause interface.
     * gives the player the choice to restart or exit.
     */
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
            level.saveGameState("saves/profile" + profileNum + "_level" + profile.getLastLevel() + "_save.txt");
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

    /**
     * Restart by starting a new instance of game with the same fields.
     */
    private void restartLevel() {
        try {
            // Stop the current timeline
            tickTimeline.stop();

            // Create a new game instance with the same profile
            Game newGame = new Game(stage, profile, profileNum, mainMenu);
            newGame.start();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    /**
     * Go back to Main interface.
     */
    private void returnToMainMenu() {
        try {
            mainMenu.start(stage);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Check status of the game via win/loss condition from level.
     */
    private void checkLevelStatus() {
        Boolean status = level.getLevelStatus();
        if (status == null) {
            return;
        }
        tickTimeline.stop();

        // Save immediately when level status changes (player reached exit)
        if (status) {
            // Update the profile's score for this level
            String levelName = "Level" + profile.getLastLevel();
            int currentScore = level.getScore();
            int previousScore = profile.getLevelScore(levelName);

            // Only update if this is a better score
            if (currentScore > previousScore) {
                profile.setLevelScore(levelName, currentScore);
            }

            // Update profile for next level
            int nextLevel = profile.getLastLevel() + 1;
            File nextLevelFile = new File("levels/Level" + nextLevel + ".txt");

            if (!nextLevelFile.exists()) {
                nextLevel = 1;
            }

            profile.setLastLevel(nextLevel);
            mainMenu.saveProfile(profileNum, profile);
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
     * Winning interface which gives the option of either going back to menu,
     * or continuing to the next level.
     */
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

    /**
     * Load the next level by passing profile,
     * which has a lastLevel field,
     * within the parameters of game.
     */
    private void loadNextLevel() {
        try {
            Game newGame = new Game(stage, profile, profileNum, mainMenu);
            newGame.start();
        } catch (FileNotFoundException e) {
            returnToMainMenu();
        }
    }

    /**
     * Loss screen which gives the option to either exit or restart.
     */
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

    /**
     * Sets save file path.
     *
     * @param path the path
     */
    public void setSaveFilePath(String path) {
        this.saveFilePath = path;
    }
}

package game;

import game.entities.Entity;
import game.level.*;
import game.entities.FlyingAssassin;
import game.entities.Player;
import game.level.Colour;
import game.level.Coord;
import game.level.Tile;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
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
import java.util.List;

public class Game {

    private static final int WINDOW_WIDTH = 800;
    private static final int WINDOW_HEIGHT = 550;

    // The width and height (in pixels) of each cell that makes up the game.
    private static final int GRID_CELL_WIDTH = 50;
    private static final int GRID_CELL_HEIGHT = 50;

    // The canvas and stage in the GUI. This needs to be a global variable
    private Stage stage;
    private Canvas canvas;

    // GAME variables
    private Level level;
    private Label scoreLabel;
    private Label timeLabel;
    private SaveProfile profile;
    private int profileNum;

    // Entities
    private Player player;
    private FlyingAssassin flyingAssassin;
    private List<Entity> entities;

    // Loaded images
    private Image tileImage;

    // Timeline which will cause tick method to be called periodically.
    private Timeline tickTimeline;

    public Game(Stage stage, SaveProfile profile, int profileNum) {
        this.stage = stage;
        this.profile = profile;
        this.profileNum = profileNum;
    }

    // START GAME
    public void start() throws FileNotFoundException {
        tileImage = new Image("/assets/tile.png");
        level = new Level(profile.toString());

        entities = level.getEntities();

        // Find the player from the entities list
        for (Entity entity : entities) {
            if (entity instanceof Player) {
                player = (Player) entity;
            } else if (entity instanceof FlyingAssassin) {
                flyingAssassin = (FlyingAssassin) entity;
            }
        }

        Pane root = buildGUI();
        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);

        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::processKeyEvent);

        drawGame();
        stage.setScene(scene);
        stage.show();
    }

    // PROCESS KEYS
    public void processKeyEvent(KeyEvent event) {
        int directionX = 0;
        int directionY = 0;

        switch (event.getCode()) {
            case RIGHT:
                player.setImage(new Image("/assets/player/playerRight.png"));
                directionX = 1;
                break;
            case LEFT:
                player.setImage(new Image("/assets/player/playerLeft.png"));
                directionX = -1;
                break;
            case UP:
                player.setImage(new Image("/assets/player/playerUp.png"));
                directionY = -1;
                break;
            case DOWN:
                player.setImage(new Image("/assets/player/playerDown.png"));
                directionY = 1;
                break;
            case ESCAPE:
                showPauseMenu();
                break;
            default:
                break;
        }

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

    /**
     * Create the GUI.
     * @return The panel that contains the created GUI.
     */
    private Pane buildGUI() {
        // Create top-level panel that will hold all GUI nodes.
        BorderPane root = new BorderPane();

        // Create the canvas that we will draw on.
        // We store this as a gloabl variable so other methods can access it.
        canvas = new Canvas();
        root.setCenter(canvas);

        // Create a toolbar with some nice padding and spacing
        HBox toolbar = new HBox();
        toolbar.setSpacing(10);
        toolbar.setPadding(new Insets(10, 10, 10, 10));
        root.setTop(toolbar);

        // Create the toolbar content
        scoreLabel = new Label("Score: 0");
        timeLabel = new Label("Time: 0");
        toolbar.getChildren().addAll(scoreLabel, timeLabel);

        tickTimeline = new Timeline(new KeyFrame(Duration.millis(1000), e -> tick()));
        tickTimeline.setCycleCount(Animation.INDEFINITE);
        tickTimeline.play();

        // Finally, return the border pane we built up.
        return root;
    }

    // DRAW THE SCENE
    /**
     * Draw the game on the canvas.
     */
    public void drawGame() {
        // Get the Graphic Context of the canvas. This is what we draw on.
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // We multiply by the cell width and height to turn a coordinate in our grid into a pixel coordinate.
        // We draw the row at y value 2.
        // Draw tiles from the Level
        Tile[][] board = level.getBOARD();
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
                drawColoredTile(gc, colours[0], x * GRID_CELL_WIDTH, y * GRID_CELL_HEIGHT, tileW, tileH);
                drawColoredTile(gc, colours[1], x * GRID_CELL_WIDTH + tileW, y * GRID_CELL_HEIGHT, tileW, tileH);
                drawColoredTile(gc, colours[2], x * GRID_CELL_WIDTH, y * GRID_CELL_HEIGHT + tileH, tileW, tileH);
                drawColoredTile(gc, colours[3], x * GRID_CELL_WIDTH + tileW, y * GRID_CELL_HEIGHT + tileH, tileW, tileH);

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
        if (level.getEntities().contains(player)) {
            player.draw(gc, GRID_CELL_WIDTH, GRID_CELL_HEIGHT);
        } else {
            level.setLevelStatus(false);
        }
        if (flyingAssassin != null) {
            flyingAssassin.draw(gc, GRID_CELL_WIDTH, GRID_CELL_HEIGHT);
        }

        scoreLabel.setText("Score: " + level.getScore());
        timeLabel.setText("Time: " + level.getTimeRemaining());
    }

    /**
     * Draw a tile with color adjustment applied
     */
    private void drawColoredTile(GraphicsContext gc, Colour colour, double x, double y, double width, double height) {
        gc.save();

        ColorAdjust colorAdjust = new ColorAdjust();
        colorAdjust.setHue(getColourHue(colour));
        colorAdjust.setSaturation(1.0);
        gc.setEffect(colorAdjust);

        gc.drawImage(tileImage, x, y, width, height);

        gc.restore(); // (removes effect)
    }

    /**
     * Get the hue value for a color (range -1.0 to 1.0)
     * @param c The color enum
     * @return Hue value
     */
    private double getColourHue(Colour c) {
        switch (c) {
            case RED:     return 0.0;
            case YELLOW:  return 0.333;
            case GREEN:   return 0.667;
            case CYAN:    return 1.0;
            case BLUE:    return -0.567;
            case MAGENTA: return -0.333;
            default:      return 0;
        }
    }

    // WIP !!!!!!!!!!!!!!!!!!!!!!!!!! OLD VERSION LIAM PROVIDED
    /**
     * This method is called periodically by the tick timeline
     * and would for, example move, perform logic in the game,
     * this might cause the bad guys to move (by e.g., looping
     * over them all and calling their own tick method).
     */
    public void tick() {
        level.decrementTime();

        // Only update flyingAssassin if it exists
        if (flyingAssassin != null) {
            flyingAssassin.updateAI(level);
        }

        drawGame();
        checkLevelStatus();
    }

    private void showPauseMenu() {
        tickTimeline.stop();

        Stage pauseStage = new Stage();
        pauseStage.initOwner(stage);
        pauseStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        pauseStage.setOnCloseRequest(e -> e.consume()); // Prevent closing with X

        VBox menu = new VBox(20);
        menu.setAlignment(javafx.geometry.Pos.CENTER);
        menu.setPadding(new Insets(50));

        Label title = new Label("PAUSED");
        title.setStyle("-fx-font-size: 36px;");

        Button resume = new Button("Resume");
        Button restart = new Button("Restart");
        Button mainMenu = new Button("Main Menu");

        resume.setOnAction(e -> { pauseStage.close(); tickTimeline.play(); });
        restart.setOnAction(e -> { pauseStage.close(); restartLevel(); });
        mainMenu.setOnAction(e -> { pauseStage.close(); returnToMainMenu(); });

        menu.getChildren().addAll(title, resume, restart, mainMenu);
        pauseStage.setScene(new Scene(menu, 300, 300));
        pauseStage.showAndWait();
    }

    private void restartLevel() {
        try {
            // Stop the current timeline
            tickTimeline.stop();

            // Create a new game instance with the same profile
            Game newGame = new Game(stage, profile, profileNum);
            newGame.start();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    private void returnToMainMenu() {
        try {
            Main menu = new Main();
            menu.start(stage);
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

        // Save immediately when level status changes (player reached exit)
        if (status) {
            // Add score to high score table
            HighScoreTable highScoreTable = new HighScoreTable(profile.getLastLevel());
            highScoreTable.addScore(profile.getPlayerName(), level.getScore());

            // Update profile for next level
            int nextLevel = profile.getLastLevel() + 1;
            File nextLevelFile = new File("levels/Level" + nextLevel + ".txt");

            if (!nextLevelFile.exists()) {
                nextLevel = 1;
            }

            profile.setLastLevel(nextLevel);
            Main main = new Main();
            main.saveProfile(profileNum, profile);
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
        winStage.setOnCloseRequest(e -> e.consume());

        VBox menu = new VBox(20);
        menu.setAlignment(javafx.geometry.Pos.CENTER);
        menu.setPadding(new Insets(50));

        Label title = new Label("COMPLETE!");
        title.setStyle("-fx-font-size: 36px;");

        Button nextLevel = new Button("Next Level");
        Button mainMenu = new Button("Main Menu");

        nextLevel.setOnAction(e -> {
            winStage.close();
            loadNextLevel();
        });

        mainMenu.setOnAction(e -> {
            winStage.close();
            returnToMainMenu();
        });

        menu.getChildren().addAll(title, nextLevel, mainMenu);
        winStage.setScene(new Scene(menu, 300, 300));
        winStage.showAndWait();
    }

    private void loadNextLevel() {
        try {
            Game newGame = new Game(stage, profile, profileNum);
            newGame.start();
        } catch (FileNotFoundException e) {
            returnToMainMenu();
        }
    }

    private void saveAndReturn() {
        returnToMainMenu();
    }

    private void showLoseScreen() {
        Stage loseStage = new Stage();
        loseStage.initOwner(stage);
        loseStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        loseStage.setOnCloseRequest(e -> e.consume());

        VBox menu = new VBox(20);
        menu.setAlignment(javafx.geometry.Pos.CENTER);
        menu.setPadding(new Insets(50));

        Label title = new Label("GAME OVER");
        title.setStyle("-fx-font-size: 36px;");

        Button restart = new Button("Restart");
        Button mainMenu = new Button("Main Menu");

        restart.setOnAction(e -> {
            loseStage.close();
            restartLevel();
        });

        mainMenu.setOnAction(e -> {
            loseStage.close();
            returnToMainMenu();
        });

        menu.getChildren().addAll(title, restart, mainMenu);
        loseStage.setScene(new Scene(menu, 300, 300));
        loseStage.showAndWait();
    }
}
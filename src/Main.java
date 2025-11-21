import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.FileNotFoundException;

/**
 * Sample application that demonstrates the use of JavaFX Canvas for a Game.
 * This class is intentionally not structured very well. This is just a starting point to show
 * how to draw an image on a canvas, respond to arrow key presses, use a tick method that is
 * called periodically, and use drag and drop.
 * 
 * Do not build the whole application in one file. This file should probably remain very small.
 *
 * @author Liam O'Reilly
 */
public class Main extends Application {
	// The dimensions of the window
	private static final int WINDOW_WIDTH = 800;
	private static final int WINDOW_HEIGHT = 600;

	// The width and height (in pixels) of each cell that makes up the game.
	private static final int GRID_CELL_WIDTH = 50;
	private static final int GRID_CELL_HEIGHT = 50;
	
	// The width of the grid in number of cells.
	private static final int GRID_WIDTH = 12;
	
	// The canvas in the GUI. This needs to be a global variable
	// (in this setup) as we need to access it in different methods.
	// We could use FXML to place code in the controller instead.
	private Canvas canvas;
    private Level level;
    private Player player;
    private FlyingAssassin flyingAssassin;
		
	// Loaded images
	private Image iconImage;
    private Image tileImage;

	// Timeline which will cause tick method to be called periodically.
	private Timeline tickTimeline; 
	
	/**
	 * Setup the new application.
	 * @param primaryStage The stage that is to be used for the application.
	 */
	public void start(Stage primaryStage) throws FileNotFoundException {
		// Load images. Note we use png images with a transparent background.
		iconImage = new Image("/assets/icon.png");
        tileImage = new Image("/assets/tile.png");
        level = new Level("Level1.txt");

        player = new Player(0, 0);
        flyingAssassin = level.getFlyingAssassin();

		// Build the GUI 
		Pane root = buildGUI();
		
		// Create a scene from the GUI
		Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
				
		// Register an event handler for key presses.
		// This causes the processKeyEvent method to be called each time a key is pressed.
		scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> processKeyEvent(event));
				
		// Register a tick method to be called periodically.
		// Make a new timeline with one keyframe that triggers the tick method every half a second.
		tickTimeline = new Timeline(new KeyFrame(Duration.millis(500), event -> tick()));
		 // Loop the timeline forever
		tickTimeline.setCycleCount(Animation.INDEFINITE);
		// We start the timeline upon a button press.
		
		// Display the scene on the stage
		drawGame();
		primaryStage.setScene(scene);
		primaryStage.show();
	}

    public void processKeyEvent(KeyEvent event) {
        Coord newPosition = null;

        switch (event.getCode()) {
            case RIGHT:
                player.setImage(new Image("/assets/player/playerRight.png"));
                newPosition = level.isValidMove(player.getPosition(), 1, 0);
                break;
            case LEFT:
                player.setImage(new Image("/assets/player/playerLeft.png"));
                newPosition = level.isValidMove(player.getPosition(), -1, 0);
                break;
            case UP:
                player.setImage(new Image("/assets/player/playerUp.png"));
                newPosition = level.isValidMove(player.getPosition(), 0, -1);
                break;
            case DOWN:
                player.setImage(new Image("/assets/player/playerDown.png"));
                newPosition = level.isValidMove(player.getPosition(), 0, 1);
                break;
            default:
                break;
        }

        if (newPosition != null) {
            player.setPosition(newPosition);
        }

        drawGame();
        event.consume();
    }
	
	/**
	 * Draw the game on the canvas.
	 */
	public void drawGame() {
		// Get the Graphic Context of the canvas. This is what we draw on.
		GraphicsContext gc = canvas.getGraphicsContext2D();
		

		
		// Draw row of dirt images
		// We multiply by the cell width and height to turn a coordinate in our grid into a pixel coordinate.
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
                drawColoredTile(gc, colours[0], x * GRID_CELL_WIDTH, y * GRID_CELL_HEIGHT, tileW, tileH);
                drawColoredTile(gc, colours[1], x * GRID_CELL_WIDTH + tileW, y * GRID_CELL_HEIGHT, tileW, tileH);
                drawColoredTile(gc, colours[2], x * GRID_CELL_WIDTH, y * GRID_CELL_HEIGHT + tileH, tileW, tileH);
                drawColoredTile(gc, colours[3], x * GRID_CELL_WIDTH + tileW, y * GRID_CELL_HEIGHT + tileH, tileW, tileH);
            }
        }
		
		// Draw player at current location
        player.draw(gc, GRID_CELL_WIDTH, GRID_CELL_HEIGHT);
        flyingAssassin.draw(gc, GRID_CELL_WIDTH, GRID_CELL_HEIGHT);
	}
	
	/**
	 * Reset the player's location and move them back to (0,0). 
	 */
    public void resetPlayerLocation() {
        player.reset();
        drawGame();
    }
	
	/**
	 * Move the player to roughly the center of the grid.
	 */
    public void movePlayerToCenter() {
        Tile[][] board = level.getBoard();

        int centerX = board[0].length / 2;
        int centerY = board.length / 2;

        player.setPosition(new Coord(centerX, centerY)); // pass Coord
        drawGame();
    }
	
	/**
	 * This method is called periodically by the tick timeline
	 * and would for, example move, perform logic in the game,
	 * this might cause the bad guys to move (by e.g., looping
	 * over them all and calling their own tick method). 
	 */
    public void tick() {
        Coord newPosition = level.isValidMove(player.getPosition(), 1, 0);
        if (newPosition != null) {
            player.setPosition(newPosition);
        }
        flyingAssassin.update(level);
        drawGame();

    }
	
	/**
	 * React when an object is dragged onto the canvas. 
	 * @param event The drag event itself which contains data about the drag that occurred.
	 */
	public void canvasDragDroppedOccured(DragEvent event) {
    	double x = event.getX();
        double y = event.getY();

        // Print a string showing the location.
        String s = String.format("You dropped at (%f, %f) relative to the canvas.", x, y);
    	System.out.println(s);

    	// Draw an icon at the dropped location.
    	GraphicsContext gc = canvas.getGraphicsContext2D();
    	// Draw the the image so the top-left corner is where we dropped.
    	gc.drawImage(iconImage, x, y);
    	// Draw the the image so the center is where we dropped.    	
    	// gc.drawImage(iconImage, x - iconImage.getWidth() / 2.0, y - iconImage.getHeight() / 2.0);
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
		
		// Reset Player Location Button
		Button resetPlayerLocationButton = new Button("Reset Player");
		toolbar.getChildren().add(resetPlayerLocationButton);

		// Setup the behaviour of the button.
		resetPlayerLocationButton.setOnAction(e -> {
			// We keep this method short and use a method for the bulk of the work.
			resetPlayerLocation();
		});

		// Center Player Button		
		Button centerPlayerLocationButton = new Button("Center Player");
		toolbar.getChildren().add(centerPlayerLocationButton);		

		// Set up the behaviour of the button.
		centerPlayerLocationButton.setOnAction(e -> {
			// We keep this method short and use a method for the bulk of the work.
			movePlayerToCenter();
		});
		
		// Tick Timeline buttons
		Button startTickTimelineButton = new Button("Start Ticks");
		Button stopTickTimelineButton = new Button("Stop Ticks");
		// We add both buttons at the same time to the timeline (we could have done this in two steps).
		toolbar.getChildren().addAll(startTickTimelineButton, stopTickTimelineButton);
		// Stop button is disabled by default
		stopTickTimelineButton.setDisable(true);

		// Setup the behaviour of the buttons.
		startTickTimelineButton.setOnAction(e -> {
			// Start the tick timeline and enable/disable buttons as appropriate.
			startTickTimelineButton.setDisable(true);
			tickTimeline.play();
			stopTickTimelineButton.setDisable(false);
		});

		stopTickTimelineButton.setOnAction(e -> {
			// Stop the tick timeline and enable/disable buttons as appropriate.
			stopTickTimelineButton.setDisable(true);
			tickTimeline.stop();
			startTickTimelineButton.setDisable(false);
		});

		// Setup a draggable image.
		ImageView draggableImage = new ImageView();
		draggableImage.setImage(iconImage);
        toolbar.getChildren().add(draggableImage);
        
        // This code setup what happens when the dragging starts on the image.
        // You probably don't need to change this (unless you wish to do more advanced things).
        draggableImage.setOnDragDetected(new EventHandler<MouseEvent>() {
		    public void handle(MouseEvent event) {
		        // Mark the drag as started.
		    	// We do not use the transfer mode (this can be used to indicate different forms
		    	// of drags operations, for example, moving files or copying files).
		    	Dragboard db = draggableImage.startDragAndDrop(TransferMode.ANY);

		    	// We have to put some content in the clipboard of the drag event.
		    	// We do not use this, but we could use it to store extra data if we wished.
                ClipboardContent content = new ClipboardContent();
                content.putString("Hello");
                db.setContent(content);
                
		    	// Consume the event. This means we mark it as dealt with. 
		        event.consume();
		    }
		});
		
        // This code allows the canvas to receive a dragged object within its bounds.
        // You probably don't need to change this (unless you wish to do more advanced things).
        canvas.setOnDragOver(new EventHandler<DragEvent>() {
            public void handle(DragEvent event) {
		        // Mark the drag as acceptable if the source was the draggable image.
            	// (for example, we don't want to allow the user to drag things or files into our application)
            	if (event.getGestureSource() == draggableImage) {
    		    	// Mark the drag event as acceptable by the canvas.
            		event.acceptTransferModes(TransferMode.ANY);
    		    	// Consume the event. This means we mark it as dealt with.
            		event.consume();
            	}
            }
        });
        
        // This code allows the canvas to react to a dragged object when it is finally dropped.
        // You probably don't need to change this (unless you wish to do more advanced things).
        canvas.setOnDragDropped(new EventHandler<DragEvent>() {
            public void handle(DragEvent event) {                
            	// We call this method which is where the bulk of the behaviour takes place.
            	canvasDragDroppedOccured(event);
            	// Consume the event. This means we mark it as dealt with.
            	event.consume();
             }
        });
        
		// Finally, return the border pane we built up.
        return root;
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

            // i have arrived guys
	public static void main(String[] args) {
		launch(args);
	}
}
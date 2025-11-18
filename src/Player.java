import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
 * Represents the player in the game, handling position and rendering
 */
public class Player {
    private int x;
    private int y;
    private Image image;

    /**
     * Constructor for the Player class
     * @param x Initial x position on the grid
     * @param y Initial y position on the grid
     * @param image The image to represent the player
     */
    public Player(int x, int y, Image image) {
        this.x = x;
        this.y = y;
        this.image = image;
    }

    /**
     * Move the player right by one cell
     */
    public void moveRight() {
        x++;
    }

    /**
     * Move the player left by one cell
     */
    public void moveLeft() {
        x--;
    }

    /**
     * Move the player up by one cell
     */
    public void moveUp() {
        y--;
    }

    /**
     * Move the player down by one cell
     */
    public void moveDown() {
        y++;
    }

    /**
     * Set the player's position
     * @param x The x coordinate on the grid
     * @param y The y coordinate on the grid
     */
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Get the player's x position
     * @return x coordinate
     */
    public int getX() {
        return x;
    }

    /**
     * Get the player's y position
     * @return y coordinate
     */
    public int getY() {
        return y;
    }

    /**
     * Draw the player on the canvas
     * @param gc GraphicsContext to draw on
     * @param cellWidth Width of each grid cell in pixels
     * @param cellHeight Height of each grid cell in pixels
     */
    public void draw(GraphicsContext gc, int cellWidth, int cellHeight) {
        gc.drawImage(image, x * cellWidth, y * cellHeight);
    }

    /**
     * Reset the player to the origin (0, 0)
     */
    public void reset() {
        x = 0;
        y = 0;
    }
}
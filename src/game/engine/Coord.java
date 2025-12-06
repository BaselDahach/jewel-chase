package game.engine;

/**.
 * Represents a coordinate position on the game board
 * @author Basel Dahach
 */
public class Coord {
    private int x;
    private int y;

    /**
     * Constructor for Coord class.
     * @param x The x coordinate
     * @param y The y coordinate
     */
    public Coord(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Get the x coordinate.
     * @return x coordinate
     */
    public int getX() {
        return x;
    }

    /**
     * Get the y coordinate.
     * @return y coordinate
     */
    public int getY() {
        return y;
    }

    /**
     * Set the x coordinate.
     * @param x The new x coordinate
     */
    public void setX(int x) {
        this.x = x;
    }

    /**
     * Set the y coordinate.
     * @param y The new y coordinate
     */
    public void setY(int y) {
        this.y = y;
    }

    /**
     * Set both coordinates.
     * @param x The new x coordinate
     * @param y The new y coordinate
     */
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
}

import java.awt.geom.Rectangle2D;

/**
 * Stores items and can be occupied by Entities, holding logic for interactions between them
 */
public class Tile {
    private int x;
    private int y;
    private Item item;
    private Colour[] tileColours = new Colour[3];


    static void main() {

    }

    /**
     * Constructor for the Tile class
     * @param x Position on x-axis
     * @param y Position on y-axis
     * @param item Item stored on the tile
     * @param tileColours Array of colours used to build up a tile
     */
    Tile(int x, int y, Item item, Colour[] tileColours) {
        this.x = x;
        this.y = y;
        this.item = item;
        this.tileColours = tileColours;
    }


    /**
     * Returns variable X
     * @return X
     */
    public int getX() {
        return x;
    }

    /**
     * Returns variable Y
     * @return Y
     */
    public int getY() {
        return y;
    }
}

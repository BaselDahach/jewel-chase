import java.awt.geom.Rectangle2D;

/**
 * Stores items and can be occupied by Entities, holding logic for interactions between them
 */
public class Tile {
    private final int x;
    private final int y;
    private final Item item;
    private Colour[] colours = new Colour[4];
    private GroundMover occupant;


    static void main() {

    }

    /**
     * Constructor for the Tile class
     * @param x Position on x-axis
     * @param y Position on y-axis
     * @param item Item stored on the tile
     * @param colours Array of colours used to build up a tile
     */
    Tile(int x, int y, Item item, Colour[] colours) {
        this.x = x;
        this.y = y;
        this.item = item;
        this.colours = colours;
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

    /**
     * returns the colours array of the tile
     * @return colours
     */
    public Colour[] getColours() { return colours; }
}

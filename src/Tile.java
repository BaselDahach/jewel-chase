import java.awt.geom.Rectangle2D;

/**
 * Stores items and can be occupied by Entities, holding logic for interactions between them
 */
public class Tile {
    private final Item item;
    private Colour[] colours = new Colour[4];
    private GroundMover occupant;


    static void main() {

    }

    /**
     * Constructor for the Tile class
     * @param item Item stored on the tile
     * @param colours Array of colours used to build up a tile
     */
    Tile(Item item, Colour[] colours) {
        this.item = item;
        this.colours = colours;
    }

    /**
     * returns the colours array of the tile
     * @return colours
     */
    public Colour[] getColours() { return colours; }

}

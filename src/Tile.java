/**
 * Stores items and can be occupied by Entities, holding logic for interactions between them
 */
public class Tile {
    private final Item item;
    private Colour[] colours = new Colour[4];
    private GroundMover occupant;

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
     * Check if this tile shares at least one color with another set of colors
     * @param otherColours The colors to compare with
     * @return true if at least one color matches, false otherwise
     */
    public boolean hasCommonColour(Colour[] otherColours) {
        for (Colour thisColour : this.colours) {
            for (Colour otherColour : otherColours) {
                if (thisColour == otherColour) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * returns the colours array of the tile
     * @return colours
     */
    public Colour[] getColours() { return colours; }

}

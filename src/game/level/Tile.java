package game.level;

import game.entities.Entity;
import game.entities.GroundMover;
import game.entities.Player;
import game.items.Collectable;
import game.items.Item;

/**
 * Stores items and can be occupied by Entities, holding logic for interactions
 * between them.
 * @author Basel Dahach
 * @author Jacob Langley
 */
public class Tile {
    private Item item;
    private Colour[] colours;
    private Entity occupant;

    /**
     * Constructor for the Tile class.
     * @param item Item stored on the tile
     * @param colours Array of colours used to build up a tile
     */
    Tile(Item item, Colour[] colours) {
        this.item = item;
        this.colours = colours;
    }

    /**
     * Check if this tile shares at least one color with another set of colors.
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
     * returns the colours array of the tile.
     * @return colours
     */
    public Colour[] getColours() {
        return colours;
    }

    /**
     * Gets item.
     * @return item
     */
    public Item getItem() {
        return item;
    };

    /**
     * sets item.
     * @param item value to change to
     */
    public void setItem(Item item) {
        this.item = item;
    }

    /**
     * removes item on tile.
     */
    public void removeItem() {
        this.item = null;
    }

    /**
     * Checks if the tile has an item.
     * @return Bool for if there is an item
     */
    public boolean hasItem() {
        return item != null;
    }

    /**
     * Handle collection by any entity.
     * Player collects score, thieves just remove item.
     * @param collector The entity moving onto this tile
     * @return score value if Player collected, else null
     */
    public int collectItem(GroundMover collector) {
        if (item == null) {
            return 0;
        }

        int value = 0;
        if (collector instanceof Player && item instanceof Collectable cItem) {
            value = cItem.onCollection();
        }
        removeItem(); // collected by anyone
        return value;
    }

    /**
     * Gets occupying entity.
     * @return entity on the tile
     */
    public Entity getOccupant() {
        return occupant;
    }


    /**
     * Sets tiles occupant.
     * @param occupant new occupant
     */
    public void setOccupant(Entity occupant) {
        this.occupant = occupant;
    }
}

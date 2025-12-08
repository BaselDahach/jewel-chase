package game.items;

import game.engine.Coord;

/**
 * Represents a lever that when collected, removes all gates of the
 * corresponding color
 * Levers are collectable items that affect gate objects in the level.
 * @author James Alfonsi
 */
public class Lever extends Collectable {

    /**
     * Private constructor for Lever creation.
     * @param position The coordinate position of the lever
     * @param leverType The type of lever (0 for red, 1 for green)
     */
    private Lever(Coord position, int leverType) {
        super(position, leverType);
    }

    /**
     * Factory method to create a lever based on type number
     * @param leverType 0 for red lever, 1 for green lever
     * @param position The position on the board
     * @return A new Lever instance, or null if invalid type
     */
    public static Lever createFromType(int leverType, Coord position) {
        return new Lever(position, leverType);
    }

    /**
     * Gets the type of this lever.
     * @return The lever type (0 for red, 1 for green)
     */
    public int getLeverType() {
        return value;
    }
}

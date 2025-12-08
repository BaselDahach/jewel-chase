package game.items;

import game.engine.Coord;

/**
 * Represents a colored gate that blocks movement until the corresponding
 * lever is collected.
 * Gates are removed from the level when their matching lever is collected
 * @author James Alfonsi
 */
public class Gate extends UnCollectable {

    /**
     * Private constructor for Gate creation.
     * @param position The coordinate position of the gate
     * @param gateType The type of gate (0 for red, 1 for green)
     */
    private Gate(Coord position, int gateType) {
        super(position, gateType);
    }

    /**
     * Factory method to create a gate based on type.
     * @param gateType The type of gate (0 for red, 1 for green)
     * @param position The coordinate position of the gate
     * @return A new Gate instance, or null if invalid type
     */
    public static Gate createFromType(int gateType, Coord position) {
        return new Gate(position, gateType);
    }

    /**
     * Determines if an entity can pass through this gate.
     * @return false always, as gates always block movement
     */
    @Override
    public boolean onInteraction() {
        return false;
    }

    /**
     * Gets the type of this gate.
     * @return The gate type (0 for red, 1 for green)
     */
    public int getGateType() {
        return value;
    }
}

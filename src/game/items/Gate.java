package game.items;

import javafx.scene.image.Image;
import game.engine.Coord;

/**
 * Represents a colored gate that blocks movement until the corresponding lever is collected.
 * Gates are removed from the level when their matching lever is collected
 * @author James Alfonsi
 */
public class Gate extends UnCollectable {

    /**
     * Private constructor for Gate creation.
     * @param icon The image icon for the gate
     * @param position The coordinate position of the gate
     * @param gateType The type of gate (0 for red, 1 for green)
     */
    private Gate(Image icon, Coord position, int gateType) {
        super(icon, position, gateType); // 0 = red, 1 = green
    }

    /**
     * Factory method to create a gate based on type.
     * @param gateType The type of gate (0 for red, 1 for green)
     * @param position The coordinate position of the gate
     * @return A new Gate instance, or null if invalid type
     */
    public static Gate createFromType(int gateType, Coord position) {
        String imagePath = gateType == 0
                ? "/assets/lever-gate/Gate_Red.png"
                : "/assets/lever-gate/Gate_Green.png";

        return new Gate(new Image(imagePath), position, gateType);
    }

    /**
     * Determines if an entity can pass through this gate.
     * @return false always, as gates always block movement
     */
    @Override
    public boolean onInteraction() {
        return false; // Always blocks movement
    }

    /**
     * Gets the type of this gate.
     * @return The gate type (0 for red, 1 for green)
     */
    public int getGateType() {
        return value; // 0 = red, 1 = green
    }
}

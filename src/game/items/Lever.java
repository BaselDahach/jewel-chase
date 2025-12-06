package game.items;

import game.engine.Coord;
import javafx.scene.image.Image;

/**
 * Represents a lever that when collected, removes all gates of the corresponding color
 * Levers are collectable items that affect gate objects in the level
 * @author James Alfonsi
 */
public class Lever extends Collectable {
    private static final String RED_LEVER_IMAGE =
            "/assets/lever-gate/Lever_Red.png";
    private static final String GREEN_LEVER_IMAGE =
            "/assets/lever-gate/Lever_Green.png";

    private Lever(Image icon, Coord position, int leverType) {
        super(icon, position, leverType);
    }

    /**
     * Factory method to create a lever based on type number
     * @param leverType 0 for red lever, 1 for green lever
     * @param position The position on the board
     * @return A new Lever instance, or null if invalid type
     */
    public static Lever createFromType(int leverType, Coord position) {
        switch (leverType) {
            case 0:
                return new Lever(
                        new Image(RED_LEVER_IMAGE),
                        position,
                        0
                );

            case 1:
                return new Lever(
                        new Image(GREEN_LEVER_IMAGE),
                        position,
                        1
                );

            default:
                return null;
        }
    }
}

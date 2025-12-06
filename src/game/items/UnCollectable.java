package game.items;

import javafx.scene.image.Image;
import game.engine.Coord;

/**
 * Abstract base class for items that cannot be collected but can be interacted with.
 * Uncollectable items block movement or have other interactive effects
 * @author James Alfonsi
 * @author Mohammed Almarri
 */
public abstract class UnCollectable extends Item {

    /**
     * Constructs an UnCollectable item.
     * @param icon The image icon for the item
     * @param position The coordinate position of the item
     * @param value The value or type identifier for the item
     */
    public UnCollectable(Image icon, Coord position, int value) {
        super(icon, position, value);
    }

    /**
     * Called when an entity interacts with this uncollectable.
     * @return true if entity can pass through, false if blocked
     */
    public abstract boolean onInteraction();
}

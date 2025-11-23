package game.items;

import javafx.scene.image.Image;
import game.level.Coord;

public abstract class UnCollectable extends Item {

    public UnCollectable(Image icon, Coord position, int value) {
        super(icon, position, value);
    }

    /**
     * Called when an entity interacts with this uncollectable
     * @return true if entity can pass through, false if blocked
     */
    public abstract boolean onInteraction();
}
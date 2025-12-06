package game.items;

import game.engine.Coord;
import javafx.scene.image.Image;

/**
 * Abstract class that represents collectable items by GroundMovers.
 * @author Haotian Zhao
 */
public abstract class Collectable extends Item {

    /**
     * Constructs a Collectable item with the specified properties.
     * @param icon The image icon representing the collectable
     * @param position The coordinate position on the game board
     * @param value The value or score provided when collected
     */
    public Collectable(Image icon, Coord position, int value) {
        super(icon, position, value);
    }

    /**
     * Handles the collection of this item by an entity.
     * @return The value or score that this collectable provides when collected
     */
    public int onCollection() {
        return value;
    };
}

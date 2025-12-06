package game.items;

import javafx.scene.image.Image;
import game.engine.Coord;

/**
 * Abstract class that represents items held by tiles.
 */
public abstract class Item {
    protected Image icon;
    protected Coord position;
    protected int value;

    /**
     * Constructs an Item with the specified properties.
     * @param icon The image icon representing the item
     * @param position The coordinate position on the game board
     * @param value The value or type identifier for the item
     */
    public Item(Image icon, Coord position, int value) {
        this.icon = icon;
        this.position = position;
        this.value = value;
    }

    /**
     * Gets the image icon of this item.
     * @return The Image object representing this item
     */
    public Image getIcon() {
        return icon;
    }

    /**
     * Gets the value of this item.
     * @return The value or type identifier for this item
     */
    public int getValue() {
        return value;
    }

    /**
     * Gets the coordinate position of this item.
     * @return The Coord object representing this item's position
     */
    public Coord getCoord() {
        return position;
    }
}

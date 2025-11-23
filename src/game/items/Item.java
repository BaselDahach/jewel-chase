package game.items;

import javafx.scene.image.Image;
import game.level.Coord;

/**
 * Abstract class that represents items held by tiles
 */
public abstract class Item {
    protected Image icon;
    protected Coord position;
    protected int value;

    public Item(Image icon, Coord position, int value) {
        this.icon = icon;
        this.position = position;
        this.value = value;
    }

    public Image getIcon() { return icon; }

    public int getValue() { return value; }

    public Coord getCoord() { return position; }
}

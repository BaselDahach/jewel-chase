package game.items;

import game.level.Coord;
import javafx.scene.image.Image;

/**
 * Abstract class that represents collectable items by GroundMovers
 */
public abstract class Collectable extends Item {

    public Collectable(Image icon, Coord position, int value) {
        super(icon, position, value);
    }

    public int onCollection() {
        return value;
    };
}

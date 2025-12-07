package game.items;

import javafx.scene.image.Image;
import game.engine.Coord;

/**
 * Represents an exit door that can be opened when all required items are collected.
 * The door blocks movement until the required number of items are collected
 * @author Mohammed Almarri
 */
public class Door extends UnCollectable {
    private boolean open = false;

    /**
     * Constructs a Door at the specified position.
     * @param position The coordinate position of the door
     * @param itemsRequired The number of items required to open this door
     */
    public Door(Coord position, int itemsRequired) {
        super(position, itemsRequired);
    }

    /**
     * Checks if the door should open based on the number of items collected.
     * @param itemsRequired number of items to be collected on the level
     */
    public void checkOpen(int itemsRequired) {
        System.out.println(itemsRequired + " Hmm? " + value);
        if (itemsRequired >= value) {
            open = true;
        }
    }
    /**
     * Determines if an entity can pass through this door.
     * @return The current open state of the door
     */
    @Override
    public boolean onInteraction() {
        return open;
    }
}

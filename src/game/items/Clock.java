package game.items;

import game.level.Coord;
import javafx.scene.image.Image;
/**
 * Represents a clock item that adds time when collected by the player
 */
public class Clock extends Collectable {

    /**
     * Constructs a Clock item at the specified position
     * @param position The coordinate position of the clock
     * @param time The amount of time to add (positive) or remove (negative) when collected
     */
    public Clock(Coord position, int time) {
        super(new Image("assets/Clock.png"), position, time);
    }
}

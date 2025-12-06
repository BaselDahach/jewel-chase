package game.items;

import game.engine.Coord;
import javafx.scene.image.Image;
/**
 * Represents a clock item that adds time when collected by the player.
 * @author Haotian Zhao
 */
public class Clock extends Collectable {

    /**
     * Constructs a Clock item at the specified position.
     * @param position The coordinate position of the clock
     * @param time The amount of time to add (or remove) when collected
     */
    public Clock(Coord position, int time) {
        super(new Image("assets/Clock.png"), position, time);
    }
}

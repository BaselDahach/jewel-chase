package game.items;

import game.level.Coord;
import javafx.scene.image.Image;

public class Clock extends Collectable {

    public Clock(Coord position, int time) {
        super(new Image("assets/Clock.png"), position, time);
    }
}

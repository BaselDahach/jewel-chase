package game.items;

import javafx.scene.image.Image;
import game.level.Coord;

public class Door extends UnCollectable {
    private boolean open = false;

    public Door(Coord position, int jewelsRequired) {
        super(new Image("/assets/door/Closed_Door.png"), position, jewelsRequired);
    }

    public void checkOpen(int jewelsCollected) {
        if (jewelsCollected >= value) {
            open = true;
            icon = new Image("/assets/door/Opened_Door.png");
        }
    }

    @Override
    public boolean onInteraction() {
        return open;
    }
}
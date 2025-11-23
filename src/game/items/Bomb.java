package game.items;

import javafx.scene.image.Image;
import game.level.Coord;

/**
 * Bomb that explodes when triggered
 */
public class Bomb extends UnCollectable {

    private static final int COUNTDOWN_TIME = 4;
    private boolean armed = false;
    private int countdown;

    public Bomb(Coord position) {
        super(new Image("/assets/bomb/Bomb_Unarmed.png"), position, COUNTDOWN_TIME);
        this.countdown = COUNTDOWN_TIME;
    }

    public void tick() {
        if (armed && countdown >= 0) {  // Changed from > 0
            countdown--;
            updateImage();
        }
    }

    private void updateImage() {
        if (!armed) {
            icon = new Image("/assets/bomb/Bomb_Unarmed.png");
        } else {
            switch (countdown) {
                case 3:
                    icon = new Image("/assets/bomb/Bomb_Time3.png");
                    break;
                case 2:
                    icon = new Image("/assets/bomb/Bomb_Time2.png");
                    break;
                case 1:
                    icon = new Image("/assets/bomb/Bomb_Time1.png");
                    break;
                case 0:
                    icon = new Image("/assets/bomb/Bomb_Explosion.png");
                    break;
            }
        }
    }

    @Override
    public boolean onInteraction() {
        armed = true;
        updateImage();
        return false; // Blocks movement like Gate
    }

    public boolean isArmed() {
        return armed;
    }

    public int getCountdown() {
        return countdown;
    }
}
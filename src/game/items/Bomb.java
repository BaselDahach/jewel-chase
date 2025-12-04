package game.items;

import javafx.scene.image.Image;
import game.level.Coord;

/**
 * Bomb that explodes when triggered.
 * @author Haotian Zhao
 */
public class Bomb extends UnCollectable {

    private static final int COUNTDOWN_TIME = 4;
    private boolean armed = false;
    private int countdown;

    /**
     * Constructs a Bomb at the specified position.
     * @param position The coordinate position of the bomb
     */
    public Bomb(Coord position) {
        super(new Image("/assets/bomb/Bomb_Unarmed.png"),
                position, COUNTDOWN_TIME);
        this.countdown = COUNTDOWN_TIME;
    }

    /**
     * Updates the bomb's countdown timer when called each game tick.
     * Decrements the countdown if the bomb is armed and countdown is active
     */
    public void tick() {
        if (armed && countdown >= 0) {  // Changed from > 0
            countdown--;
            updateImage();
        }
    }

    /**
     * Updates the bomb's visual representation based on its current state.
     * Shows different images for unarmed, countdown stages, and explosion
     */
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

    /**
     * Handles interaction when an entity triggers the bomb.
     * Arms the bomb and starts the countdown sequence
     * @return false indicating the bomb blocks movement like a gate
     */
    @Override
    public boolean onInteraction() {
        armed = true;
        updateImage();
        return false; // Blocks movement like Gate
    }

    /**
     * Checks if the bomb is currently armed and counting down.
     * @return true if the bomb is armed, false otherwise
     */
    public boolean isArmed() {
        return armed;
    }

    /**
     * Gets the current countdown value of the bomb.
     * @return The remaining countdown ticks before explosion
     */
    public int getCountdown() {
        return countdown;
    }
}

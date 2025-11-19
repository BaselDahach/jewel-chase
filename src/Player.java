/**
 * Represents the player in the game
 */
public class Player extends GroundMover {

    /**
     * Constructor for the Player class
     * @param x Initial x position on the grid
     * @param y Initial y position on the grid
     */
    public Player(int x, int y) {
        super(x, y, "/assets/player/playerRight.png");
    }

    /**
     * Reset the player to the origin (0, 0)
     */
    public void reset() {
        position.setPosition(0, 0);
    }
}
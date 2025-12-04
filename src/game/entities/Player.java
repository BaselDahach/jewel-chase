package game.entities;

/**
 * Represents the player in the game
 * @author Basel Dahach
 */
public class Player extends GroundMover {

    /**
     * Constructor for the Player class.
     *
     * @param x Initial x position on the grid
     * @param y Initial y position on the grid
     * @param direction current direction Player is facing.
     */
    public Player(int x, int y, Direction direction) {
        super(x, y, "/assets/player/playerRIGHT.png", direction);
    }

    /**
     * Reset the player to the origin (0, 0)
     */
    public void reset() {
        position.setPosition(0, 0);
    }
}
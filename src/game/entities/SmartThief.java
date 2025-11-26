package game.entities;

/**
 * Class to represent the SmartThief
 */
public class SmartThief extends GroundMover {
    /**
     * Constructs a SmartThief at the specified position
     * @param x The x-coordinate of the starting position
     * @param y The y-coordinate of the starting position
     * @param direction The initial direction smart thief is facing
     */
    public SmartThief(int x, int y, Direction direction) {
        super(x, y, "/assets/Smart_Thief.png", direction);
        this.currentDirection = direction;
    }
}

package game.entities;

import game.engine.Coord;
import game.level.*;
import javafx.scene.image.Image;

/**
 * Class to represent the Floor Following Thief.
 * @author Haotian Zhao
 * @author Jacob Langley
 */
public class FloorFollowingThief extends GroundMover implements AI {
    private final Colour COLOUR;

    /**
     * Constructs a FloorFollowingThief at the specified position
     * @param x The x-coordinate of the starting position
     * @param y The y-coordinate of the starting position
     * @param direction The initial direction the thief is facing
     * @param colour The color that this thief must follow
     */
    public FloorFollowingThief(int x, int y,
                               Direction direction, Colour colour) {
        super(x, y, "assets/floor-following-thief/FloorThief"
                + direction + ".png", direction);
        this.COLOUR = colour;
    }

    /**
     * Moves thief upon receiving update.
     * @param level The current level containing game state information
     */
    @Override
    public void updateAI(Level level) {
        // figures out which directions to try
        Direction[] leftHandRuleOrder = getLeftHandRuleOrder();
        int dx = 0;
        int dy = 0;

        //tries each direction in the order they should be attempted
        for (Direction dir : leftHandRuleOrder) {
            switch (dir) {
                case UP -> dy = -1;
                case DOWN -> dy = 1;
                case LEFT -> dx = -1;
                case RIGHT -> dx = 1;
            }
            Coord currentPos = position;
            Coord newPos = new Coord(position.getX() + dx,
                                    position.getY() + dy);

            // Move according to rules
            level.moveGroundMover(this, newPos);
            this.setCurrentDirection(dir);

            // If it hasn't actually moved...
            if (getPosition().equals(currentPos)) {
                dy = 0;
                dx = 0;
            } else {
                this.setImage(new Image(
                        "assets/floor-following-thief/FloorThief"
                        + this.getCurrentDirection() + ".png"));
                return;
            }
        }
    }

    /**
     * Ensures thief follows the left hand rule in functional specification
     * @return array of directions for the movement method to try in order
     */
    private Direction[] getLeftHandRuleOrder() {
        return switch (currentDirection) {
            case UP ->
                    new Direction[]{Direction.UP, Direction.RIGHT,
                            Direction.LEFT, Direction.DOWN};
            case RIGHT ->
                    new Direction[]{Direction.RIGHT, Direction.DOWN,
                            Direction.LEFT, Direction.UP};
            case DOWN ->
                    new Direction[]{Direction.DOWN, Direction.LEFT,
                            Direction.RIGHT, Direction.UP};
            case LEFT ->
                    new Direction[]{Direction.LEFT, Direction.UP,
                            Direction.DOWN, Direction.RIGHT};
        };
    }


    /**
     * Gets the color that this thief follows.
     *
     * @return The color assigned to this thief
     */
    public Colour getCOLOUR() {
        return COLOUR;
    }
}

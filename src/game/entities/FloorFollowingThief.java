package game.entities;

import game.level.*;
import game.items.Item;

/**
 * Class to represent the Floor Following Thief
 */
public class FloorFollowingThief extends GroundMover implements AI {
    private Colour colour;

    /**
     * Constructs a FloorFollowingThief at the specified position
     *
     * @param x The x-coordinate of the starting position
     * @param y The y-coordinate of the starting position
     * @param direction The initial direction the thief is facing
     * @param colour The color that this thief must follow
     */
    public FloorFollowingThief(int x, int y, Direction direction, Colour colour) {
        super(x, y, "/assets/Floor_Thief.png", direction);
        this.colour = colour;
        this.currentDirection = direction;
    }

    /**
     * Updates the thief's AI behavior based on the left-hand wall following rule
     *
     * @param level The current level state
     */
    @Override
    public void updateAI(Level level) {
        Direction leftTurn = getLeftDirection(currentDirection);
        Direction forward = currentDirection;
        Direction rightTurn = getRightDirection(currentDirection);
        Direction backward = getBackwardDirection(currentDirection);

    }

    /**
     * Checks if movement in the specified direction is valid.
     *
     * @param level The current level
     * @param direction The direction to check for movement
     * @return true if movement in the direction is valid, false otherwise
     */
    private boolean isMovementValid(Level level, Direction direction){
        int directionX = 0;
        int directionY = 0;
        switch (direction){
            case UP: directionY = -1; break;
            case DOWN: directionY = 1; break;
            case LEFT: directionX = -1; break;
            case RIGHT: directionX = 1; break;
        }
        Coord targetPos = new Coord(position.getX() + directionX, position.getY() + directionY);
        return level.getValidCoord(position, targetPos) != null;
    }

    /**
     * Gets the direction to the left of the current direction.
     *
     * @param direction The current direction
     * @return The direction to the left
     */
    private Direction getLeftDirection(Direction direction){
        switch (direction){
            case UP: return Direction.LEFT;
            case DOWN: return Direction.RIGHT;
            case LEFT: return Direction.DOWN;
            case RIGHT: return Direction.UP;
        }
        return direction;
    }

    /**
     * Gets the direction to the right of the current direction.
     *
     * @param direction The current direction
     * @return The direction to the right
     */
    private Direction getRightDirection(Direction direction){
        switch (direction){
            case UP: return Direction.RIGHT;
            case DOWN: return Direction.LEFT;
            case LEFT: return Direction.UP;
            case RIGHT: return Direction.DOWN;
        }
        return direction;
    }

    /**
     * Gets the direction opposite to the current direction.
     *
     * @param direction The current direction
     * @return The opposite direction
     */
    private Direction getBackwardDirection(Direction direction){
        switch (direction){
            case UP: return Direction.DOWN;
            case DOWN: return Direction.UP;
            case LEFT: return Direction.RIGHT;
            case RIGHT: return Direction.LEFT;
        }
        return direction;
    }

    /**
     * Gets the color that this thief follows.
     *
     * @return The color assigned to this thief
     */
    public Colour getColour() {
        return colour;
    }

    /**
     * Handles interaction with items (to be implemented).
     *
     * @param item The item to interact with
     */
    public void interactWithItem(Item item){

    }
}

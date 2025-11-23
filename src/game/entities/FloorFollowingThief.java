package game.entities;

import game.level.*;
import game.items.Item;

/**
 * Class to represent the Floor Following Thief
 */
public class FloorFollowingThief extends GroundMover implements AI {
    private Colour colour;

    public FloorFollowingThief(int x, int y, Direction direction, Colour colour) {
        super(x, y, "/assets/Smart_Thief.png", direction);
        this.colour = colour;
        this.currentDirection = direction;
    }
    @Override
    public Direction updateAI(Level level) {
        Direction leftTurn = getLeftDirection(currentDirection);
        Direction forward = currentDirection;
        Direction rightTurn = getRightDirection(currentDirection);
        Direction backward = getBackwardDirection(currentDirection);

        if (isMovementValid(level, leftTurn)){
            return leftTurn;
        } else if (isMovementValid(level, forward)) {
            return forward;
        } else if (isMovementValid(level, rightTurn)) {
            return rightTurn;
        }
        else{
            return backward;
        }
    }
    private boolean isMovementValid(Level level, Direction direction){
        int directionX = 0;
        int directionY = 0;
        switch (direction){
            case UP: directionY = -1; break;
            case DOWN: directionY = 1; break;
            case LEFT: directionX = -1; break;
            case RIGHT: directionX = 1; break;
        }
        return level.getValidCoord(position, directionX, directionY) != null;
    }
    private Direction getLeftDirection(Direction direction){
        switch (direction){
            case UP: return Direction.LEFT;
            case DOWN: return Direction.RIGHT;
            case LEFT: return Direction.DOWN;
            case RIGHT: return Direction.UP;
        }
        return direction;
    }
    private Direction getRightDirection(Direction direction){
        switch (direction){
            case UP: return Direction.RIGHT;
            case DOWN: return Direction.LEFT;
            case LEFT: return Direction.UP;
            case RIGHT: return Direction.DOWN;
        }
        return direction;
    }
    private Direction getBackwardDirection(Direction direction){
        switch (direction){
            case UP: return Direction.DOWN;
            case DOWN: return Direction.UP;
            case LEFT: return Direction.RIGHT;
            case RIGHT: return Direction.LEFT;
        }
        return direction;
    }
    public Colour getColour() {
        return colour;
    }
    public void interactWithItem(Item item){

    }
}

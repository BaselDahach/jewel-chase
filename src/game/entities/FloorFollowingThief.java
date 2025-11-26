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

    @Override
    public void updateAI(Level level) {
        Direction[] leftHandRuleOrder = getLeftHandRuleOrder(); // figures out which directions to try
        for(Direction dir : leftHandRuleOrder) { //tries each direction in the order they should be attempted
            if (canMoveInDirection(level, dir)) { // checks if movement is possible
                moveInDirection(level, dir); //executes the movement
                currentDirection = dir;//updates the direction of thief
                break; //stops searching after a valid move is found
            }
        }
    }
    private Direction[] getLeftHandRuleOrder() { //ensures thief always keeps to the left
        switch (currentDirection) {
            case UP:    return new Direction[]{Direction.LEFT, Direction.UP, Direction.RIGHT, Direction.DOWN};
            case RIGHT: return new Direction[]{Direction.UP, Direction.RIGHT, Direction.DOWN, Direction.LEFT};
            case DOWN:  return new Direction[]{Direction.RIGHT, Direction.DOWN, Direction.LEFT, Direction.UP};
            case LEFT:  return new Direction[]{Direction.DOWN, Direction.LEFT, Direction.UP, Direction.RIGHT};
            default:    return new Direction[]{currentDirection};
        }
    }
    private Coord calculateStep(Direction direction) {
        return switch (direction) {
            case UP -> new Coord(0, -1); //Moves up so y decreases
            case DOWN -> new Coord(0, 1); //Moves down so y increases
            case LEFT -> new Coord(-1, 0);//Moves left so x decreases
            case RIGHT -> new Coord(1, 0); //Moves right so x increases
        };
    }
    private boolean canMoveInDirection(Level level, Direction direction) { //checks if thief can move in a specific direction
        Coord step = calculateStep(direction); //we get the coords of the direction and it gets stored in step
        Coord targetPos = new Coord(getPosition().getX() + step.getX(), getPosition().getY() + step.getY());
        Coord nextPosition = level.getValidCoord(getPosition(), targetPos); //finds where we would end up if we moved

        if (nextPosition == null) return false; //can't move off the board

        Tile nextTile = level.getBOARD()[nextPosition.getY()][nextPosition.getX()]; //accesses the next tile from the game board
        return nextTile.hasCommonColour(new Colour[]{colour}); //checks if the tile has the right colour
    }

    private void moveInDirection(Level level, Direction direction) {
        Coord step = calculateStep(direction); //step contains how much to change x and y since calculateStep calls the direction
        Coord targetPos = new Coord(getPosition().getX() + step.getX(), getPosition().getY() + step.getY());
        Coord nextPosition = level.getValidCoord(getPosition(), targetPos); //finds a valid destination and uses colour matching and nextPosition ends up with coords of where we can move.

        if (nextPosition != null) {
            updatePosition(level, nextPosition); //moves
        }
    }

    private void updatePosition(Level level, Coord newPosition) {
        level.getBOARD()[getPosition().getY()][getPosition().getX()].setOccupant(null); //leaves the old tiles
        setPosition(newPosition); //Updates the coords
        Tile newTile = level.getBOARD()[getPosition().getY()][getPosition().getX()];
        newTile.setOccupant(this); //Occupies new tile

        if (newTile.hasItem()) {
            newTile.removeItem();
        }
    }
    /**
     * Gets the color that this thief follows
     * @return The color assigned to this thief
     */
    public Colour getColour() {
        return colour;
    }
}
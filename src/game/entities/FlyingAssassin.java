package game.entities;

import game.level.*;
import game.items.Item;


/**
 * Class to represent the FlyingAssassin
 */
public class FlyingAssassin extends Entity implements AI {

    public FlyingAssassin(int x, int y, Direction direction) {

        super(x, y, "/assets/Flying_Assassin.png", direction);
        this.currentDirection = direction;
    }
    @Override
    public Direction updateAI(Level level) {

        int currentX = position.getX();
        int currentY = position.getY();

        int nextX = currentX;
        int nextY = currentY;

        switch (currentDirection){
            case UP: nextY--; break;
            case DOWN: nextY++; break;
            case LEFT: nextX--; break;
            case RIGHT: nextX++; break;
        }

        if (nextX >= 0 && nextX < level.getWidth() && nextY >= 0 && nextY < level.getHeight()){
            return currentDirection;
        }
        else {
            return reverseDirection(currentDirection);
        }
    }
    private void moveDirectly(Direction direction) {
        int nextX = position.getX();
        int nextY = position.getY();

        switch (direction) {
            case UP: nextY--; break;
            case DOWN: nextY++; break;
            case LEFT: nextX--; break;
            case RIGHT: nextX++; break;
        }
        position.setX(nextX);
        position.setY(nextY);
        currentDirection = direction;
    }

    private Direction reverseDirection(Direction dir) {
        switch (dir) {
            case UP: return Direction.DOWN;
            case DOWN: return Direction.UP;
            case LEFT: return Direction.RIGHT;
            case RIGHT: return Direction.LEFT;
        }
        return dir;
    }
    public void interactWithItem(Item item){

    }

    public void update(Level level) {
        Direction chosenDirection = updateAI(level);
        moveDirectly(chosenDirection);
    }
}

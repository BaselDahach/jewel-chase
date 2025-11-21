/**
 * Class to represent the FlyingAssassin
 */
public class FlyingAssassin extends Entity {

    public FlyingAssassin(int x, int y, Direction direction) {

        super(x, y, "/assets/Flying_Assassin.png");
        this.currentDirection = direction;
    }
    private void updateBehaviour(Level level){
        int boardWidth = level.getWidth();
        int boardHeight = level.getHeight();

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
        if (nextX >=0 && nextX < boardWidth && nextY >= 0 && nextY < boardHeight){
            position.setX(nextX);
            position.setY(nextY);
        }
        else {
            reverseDirection();
        }
    }
    private void reverseDirection() {
        switch (currentDirection) {
            case UP: currentDirection = Direction.DOWN; break;
            case DOWN: currentDirection = Direction.UP; break;
            case LEFT: currentDirection = Direction.RIGHT; break;
            case RIGHT: currentDirection = Direction.LEFT ; break;
        }
    }
    public void interactWithItem(Item item){

    }

    public void update(Level level) {
        updateBehaviour(level);
    }
}

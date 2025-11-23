package game.entities;

import game.level.*;
import game.items.Item;

/**
 * Class to represent the FlyingAssassin
 */
public class FlyingAssassin extends Entity implements AI {

    public FlyingAssassin(int x, int y, Direction direction) {
        super(x, y, "/assets/Flying_Assassin.png", direction);
    }

    /**
     * Method implemented from AI interface, makes FlyingAssassin check/update its position based
     * on ticks in the Main class
     *
     * @param level Current level the Game is running
     */
    @Override
    public void updateAI(Level level) {
        int currentX = this.getPosition().getX();
        int currentY = this.getPosition().getY();

        // Is nextPos within borders
        if (!(currentX >= 0 && currentX < level.getWidth() - 1 && currentY >= 0 && currentY < level.getHeight() - 1)) {
            this.setCurrentDirection(Direction.values()[this.getCurrentDirection().ordinal() ^ 1]);
        }

        // Make the move to next tile
        switch (this.getCurrentDirection()) {
            case UP -> position.setY(currentY - 1);
            case DOWN -> position.setY(currentY + 1);
            case LEFT -> position.setX(currentX - 1);
            case RIGHT -> position.setX(currentX + 1);
        }

    }


    public void interactWithItem(Item item) {

    }
}
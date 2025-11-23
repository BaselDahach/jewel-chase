package game.entities;

import game.level.*;

/**
 * Abstract class for entities that move based on tile color matching logic
 */
public abstract class GroundMover extends Entity {

    /**
     * Constructor for GroundMover
     * @param x Initial x position on the grid
     * @param y Initial y position on the grid
     * @param imagePath Path to the entity's image
     */
    public GroundMover(int x, int y, String imagePath, Direction direction) {
        super(x, y, imagePath, direction);
    }
    protected Direction updateAI(Level level) {
        return currentDirection;
    }
}
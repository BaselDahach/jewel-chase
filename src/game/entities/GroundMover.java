package game.entities;

/**
 * Abstract class for entities that move based on tile color matching logic
 * @author Basel Dahach
 */
public abstract class GroundMover extends Entity {

    /**
     * Constructor for GroundMover.
     *
     * @param x Initial x position on the grid
     * @param y Initial y position on the grid
     * @param imagePath Path to the entity's image
     * @param direction current direction Ground mover is facing.
     */
    public GroundMover(int x, int y, String imagePath, Direction direction) {
        super(x, y, imagePath, direction);
    }

}
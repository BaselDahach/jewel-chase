package game.entities;

/**
 * Interface for entities that can move in the game.
 * @author Basel Dahach
 */
public interface Movable {

    /**
     * Get the current direction the entity is facing.
     * @return Current direction
     */
    Direction getCurrentDirection();

    /**
     * Set the direction the entity is facing.
     * @param direction The new direction
     */
    void setCurrentDirection(Direction direction);
}

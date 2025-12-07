package game.entities;

import game.engine.Coord;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
 * Abstract base class for all entities in the game.
 * @author Basel Dahach
 */
public abstract class Entity implements Movable {
    protected Coord position;
    protected Direction currentDirection;

    /**
     * Constructor for Entity.
     *
     * @param x Initial x position on the grid
     * @param y Initial y position on the grid
     * @param direction current direction entity is facing.
     */
    public Entity(int x, int y, Direction direction) {
        this.position = new Coord(x, y);
        this.currentDirection = direction;
    }

    /**
     * Get the entity's position
     *
     * @return Coord object representing position
     */
    public Coord getPosition() {
        return position;
    }

    /**
     * Set the entity's position
     * @param coord coordinate of entity
     */
    public void setPosition(Coord coord) {
        this.position = coord;
    }

    /**
     * Get the entity's current direction
     * @return Current direction
     */
    @Override
    public Direction getCurrentDirection() {
        return currentDirection;
    }

    /**
     * Set the entity's current direction.
     *
     * @param direction The new direction
     */
    @Override
    public void setCurrentDirection(Direction direction) {
        this.currentDirection = direction;
    }
}
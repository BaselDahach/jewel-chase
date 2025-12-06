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
    protected Image image;
    protected Direction currentDirection;

    /**
     * Constructor for Entity.
     *
     * @param x Initial x position on the grid
     * @param y Initial y position on the grid
     * @param imagePath Path to the entity's image
     * @param direction current direction entity is facing.
     */
    public Entity(int x, int y, String imagePath, Direction direction) {
        this.position = new Coord(x, y);
        this.image = new Image(imagePath);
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

    /**
     * Draw the entity on the canvas.
     *
     * @param gc GraphicsContext to draw on
     * @param cellWidth Width of each grid cell in pixels
     * @param cellHeight Height of each grid cell in pixels
     */
    public void draw(GraphicsContext gc, int cellWidth, int cellHeight) {
        gc.drawImage(image, position.getX() * cellWidth, position.getY() * cellHeight);
    }

    /**
     * Sets image.
     *
     * @param image the image
     */
    public void setImage(Image image) {
        this.image = image;
    }

    public Image getImage() { return image; }
}
package game.engine;

import game.entities.Entity;
import game.items.Bomb;
import game.level.Level;
import game.items.Item;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
 * Handles all rendering for the game, including entities and items.
 * Ensures consistent scaling and positioning based on tile size.
 *
 * @author Basel Dahach
 */
public class Renderer {

    private final int tileSize;
    private Level level;

    /**
     * Creates a new Renderer with the specified tile size.
     *
     * @param tileSize The size of each tile in pixels
     */
    public Renderer(int tileSize) {
        this.tileSize = tileSize;
    }

    /**
     * Renders an entity at its current position, scaled to tile size.
     *
     * @param gc The graphics context to draw on
     * @param entity The entity to render
     */
    public void renderEntity(GraphicsContext gc, Entity entity) {
        Image image = entity.getImage();
        if (image == null) {
            return;
        }

        int x = entity.getPosition().getX();
        int y = entity.getPosition().getY();

        // Draw the entity scaled to exactly fit the tile
        gc.drawImage(image,
                x * tileSize,
                y * tileSize,
                tileSize,
                tileSize);
    }

    /**
     * Renders an item at a specific tile position, scaled to tile size.
     * Handles bomb visual updates based on their state.
     *
     * @param gc The graphics context to draw on
     * @param item The item to render
     * @param tileX The x-coordinate of the tile
     * @param tileY The y-coordinate of the tile
     */
    public void renderItem(GraphicsContext gc, Item item, int tileX, int tileY) {
        Image icon;

        // Special handling for bombs - determine which image to show
        if (item instanceof Bomb bomb) {
            icon = getBombImage(bomb);
        } else {
            icon = item.getIcon();
        }

        if (icon == null) {
            return;
        }

        // Draw the item icon scaled to exactly fit the tile
        gc.drawImage(icon,
                tileX * tileSize,
                tileY * tileSize,
                tileSize,
                tileSize);
    }

    /**
     * Get the appropriate bomb image based on its state.
     *
     * @param bomb The bomb to get the image for
     * @return The image to display
     */
    private Image getBombImage(Bomb bomb) {
        if (!bomb.isArmed()) {
            return new Image("/assets/bomb/Bomb_Unarmed.png");
        }

        return switch (bomb.getCountdown()) {
            case 3 -> new Image("/assets/bomb/Bomb_Time3.png");
            case 2 -> new Image("/assets/bomb/Bomb_Time2.png");
            case 1 -> new Image("/assets/bomb/Bomb_Time1.png");
            case 0 -> new Image("/assets/bomb/Bomb_Explosion.png");
            default -> new Image("/assets/bomb/Bomb_Unarmed.png");
        };
    }

    /**
     * Renders an entity with a pixel offset (useful for animations or transitions).
     *
     * @param gc The graphics context to draw on
     * @param entity The entity to render
     * @param offsetX Pixel offset in the x direction
     * @param offsetY Pixel offset in the y direction
     */
    public void renderEntityWithOffset(GraphicsContext gc, Entity entity, double offsetX, double offsetY) {
        Image image = entity.getImage();
        if (image == null) {
            return;
        }

        int x = entity.getPosition().getX();
        int y = entity.getPosition().getY();

        gc.drawImage(image,
                x * tileSize + offsetX,
                y * tileSize + offsetY,
                tileSize,
                tileSize);
    }

    /**
     * Renders an image at custom coordinates and size (useful for UI elements).
     *
     * @param gc The graphics context to draw on
     * @param image The image to render
     * @param x X pixel coordinate
     * @param y Y pixel coordinate
     * @param width Width in pixels
     * @param height Height in pixels
     */
    public void renderImage(GraphicsContext gc, Image image, double x, double y, double width, double height) {
        if (image == null) {
            return;
        }

        gc.drawImage(image, x, y, width, height);
    }

    /**
     * Gets the tile size used by this renderer.
     *
     * @return The tile size in pixels
     */
    public int getTileSize() {
        return tileSize;
    }

    public void setLevel(Level level) { this.level = level;}
}
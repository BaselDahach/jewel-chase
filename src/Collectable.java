import javafx.scene.image.Image;

/**
 * Abstract base class for all collectable items in the game
 */
public abstract class Collectable extends Item {
    protected Coord position;
    protected boolean collected;

    /**
     * Constructor for Collectable
     * @param x Initial x position
     * @param y Initial y position
     * @param imagePath Path to the item's image
     */
    public Collectable(int x, int y, String imagePath) {
        super(new Image(imagePath), true); // collectable设为true
        this.position = new Coord(x, y);
        this.collected = false;
    }

    /**
     * Get the position of the collectable
     * @return Coord object representing position
     */
    public Coord getPosition() {
        return position;
    }

    /**
     * Check if the collectable has been collected
     * @return true if collected, false otherwise
     */
    public boolean isCollected() {
        return collected;
    }

    /**
     * Mark the collectable as collected
     */
    public void collect() {
        this.collected = true;
    }

    /**
     * Handle interaction when entity moves onto this item
     * Overrides parent's onInteraction method
     */
    @Override
    public void onInteraction() {
        if (!collected) {
            collect();
            onCollect();
        }
    }

    /**
     * Abstract method for specific collection behavior
     */
    protected abstract void onCollect();
}

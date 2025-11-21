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
     */
    public Collectable(int x, int y) {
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
     * Abstract method to handle interaction with entities
     * @param level The current level
     * @param entity The entity that collected this item
     */
    public abstract void onCollect(Level level, Entity entity);

}

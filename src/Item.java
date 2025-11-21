import javafx.scene.image.Image;

/**
 * Abstract class that handles common features of items on the board
 */
public abstract class Item {
    protected Image image;
    protected Boolean collectable;

    /**
     * Constructor for a generic item
     * @param image Item image location
     * @param collectable Determine if the item can be removed from the board by collecting
     *                    entities
     */
    public  Item (Image image, Boolean collectable) {
        this.image = image;
        this.collectable = collectable;
    }

    /**
     * Returns current image for the item.
     * not sure if needed, but it was on the design doc
     * @return current image url
     */
    public Image getImage() {
        return image;
    }

    /**
     * Changes item image, To be used in Bomb
     * @param image new image to be used.
     */
    public void setImage(Image image) {
        this.image = image;
    }

    /**
     * Determine effect that is to happen upon an entity moving onto the tile
     * To be overridden by Subclasses
     */
    public void onInteraction(){

    }
}

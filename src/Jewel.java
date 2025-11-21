import javafx.scene.image.Image;

/**
 * Jewel collectable item that adds to score when collected
 */
public class Jewel extends Collectable {
    private JewelType type;

    public Jewel(int x, int y, JewelType type) {
        super(x, y, "/assets/jewel/Item_Diamond.png"); // Use one image as default
        this.type = type;
        setImageBasedOnType();
    }

    private void setImageBasedOnType() {
        switch (type) {
            case DIAMOND:
                setImage(new Image("/assets/jewel/Item_Diamond.png"));
                break;
            case RUBY:
                setImage(new Image("/assets/jewel/Item_Ruby.png"));
                break;
            case GOLD_COIN:
                setImage(new Image("/assets/jewel/Item_GoldCoin.png"));
                break;
            case SILVER_COIN:
                setImage(new Image("/assets/jewel/Item_SilverCoin.png"));
                break;
        }
    }

    @Override
    protected void onCollect() {
        // Add different scores based on jewel type
        System.out.println(type + " collected!");
    }

    public JewelType getType() {
        return type;
    }
}
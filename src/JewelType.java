/**
 * Types of jewels with different values
 */
public enum JewelType {
    SILVER_COIN(10),    // Silver coin
    GOLD_COIN(50),      // Gold coin
    RUBY(100),          // Ruby
    DIAMOND(200);       // Diamond

    private final int value;

    JewelType(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
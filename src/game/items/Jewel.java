package game.items;

import game.engine.Coord;
import java.util.Map;

/**
 * Represents jewels that can be collected by GroundMovers with score values
 * depending on jewel.
 * @author Haotian Zhao
 */
public class Jewel extends Collectable {
    private static final Map<String, Integer> JEWEL_SCORES = Map.of(
            "SilverCoin", 5,
            "GoldCoin", 10,
            "Ruby", 25,
            "Diamond", 50
    );

    private final String jewelType;

    /**
     * Private constructor - can only be called from createFromName().
     * @param position The coordinate position of the jewel
     * @param score The score value provided when collected
     * @param jewelType The type of jewel (for identification)
     */
    private Jewel(Coord position, int score, String jewelType) {
        super(position, score);
        this.jewelType = jewelType;
    }

    /**
     * Factory method to create a jewel based on the name read from file.
     * @param name The jewel type name (e.g., "SilverCoin")
     * @param position The position on the board
     * @return A new Jewel instance, or null if the name doesn't match
     */
    public static Jewel createFromName(String name, Coord position) {
        Integer score = JEWEL_SCORES.get(name);
        if (score != null) {
            return new Jewel(position, score, name);
        }
        return null;
    }

    /**
     * Gets the type of this jewel.
     * @return The jewel type (e.g., "SilverCoin", "GoldCoin")
     */
    public String getJewelType() {
        return jewelType;
    }
}

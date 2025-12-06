package game.items;

import game.engine.Coord;
import javafx.scene.image.Image;
import java.util.Map;

/**
 * Represents jewels that can be collected by GroundMovers with score values depending on jewel.
 * @author Haotian Zhao
 */
public class Jewel extends Collectable {
    private static final Map<String, Integer> JEWEL_SCORES = Map.of(
            "SilverCoin", 5,
            "GoldCoin", 10,
            "Ruby", 25,
            "Diamond", 50
    );

    /**
     * Map containing image paths for each jewel type.
     */
    private static final Map<String, String> JEWEL_IMAGE_PATHS = Map.of(
            "SilverCoin", "/assets/jewel/SilverCoin.png",
            "GoldCoin", "/assets/jewel/GoldCoin.png",
            "Ruby", "/assets/jewel/Ruby.png",
            "Diamond", "/assets/jewel/Diamond.png"
    );

    /**
     * Private constructor - can only be called from createFromName().
     * @param icon The image icon for the jewel
     * @param position The coordinate position of the jewel
     * @param score The score value provided when collected
     */
    private Jewel(Image icon, Coord position, int score) {
        super(icon, position, score);
    }

    /**
     * Factory method to create a jewel based on the name read from file.
     * @param name The jewel type name (e.g., "SilverCoin")
     * @param position The position on the board
     * @return A new Jewel instance, or null if the name doesn't match
     */
    public static Jewel createFromName(String name, Coord position) {
        switch (name) {
            case "SilverCoin":
                return new Jewel(
                        new Image(JEWEL_IMAGE_PATHS.get("SilverCoin")),
                        position,
                        JEWEL_SCORES.get("SilverCoin")
                );

            case "GoldCoin":
                return new Jewel(
                        new Image(JEWEL_IMAGE_PATHS.get("GoldCoin")),
                        position,
                        JEWEL_SCORES.get("GoldCoin")
                );

            case "Ruby":
                return new Jewel(
                        new Image(JEWEL_IMAGE_PATHS.get("Ruby")),
                        position,
                        JEWEL_SCORES.get("Ruby")
                );

            case "Diamond":
                return new Jewel(
                        new Image(JEWEL_IMAGE_PATHS.get("Diamond")),
                        position,
                        JEWEL_SCORES.get("Diamond")
                );

            default:
                return null; // Not a valid jewel name
        }
    }
}

package game.level;

import game.engine.Coord;
import game.entities.*;
import game.items.*;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

/**
 * Handles loading level data from files.
 *
 * @author Jacob Langley
 */
public class LevelLoader {
    private static final int TIME_ADDED = 30;
    private static final int TILE_SQUARES = 4;

    /**
     * Load a level from either a fresh level file or a save file.
     *
     * @param filePath path to the level or save file
     * @param level    the Level object to populate
     * @throws FileNotFoundException if the file doesn't exist
     */
    public static void loadLevel(String filePath, Level level) throws FileNotFoundException {
        Scanner in = new Scanner(new File(filePath));

        Tile[][] board;
        if (filePath.contains("profile")) {
            String[] levelName = filePath.split("_");
            in = new Scanner(new File("levels/" + levelName[1] + ".txt"));
            board = loadBoardStructure(in);
            in = new Scanner(new File(filePath));
            in.nextLine();
        } else {
            board = loadBoardStructure(in);
        }

        // Read time
        int timeRemaining = Integer.parseInt(in.nextLine().trim());

        // Check if there's a score line (save files have this)
        int score = 0;
        int itemsCollected = 0;
        if (in.hasNextLine()) {
            String nextLine = in.nextLine().trim();
            if (!nextLine.isEmpty() && nextLine.matches("\\d+")) {
                // This is a score line (from save file)
                score = Integer.parseInt(nextLine);
                // Next line should be itemsCollected
                if (in.hasNextLine()) {
                    String itemsLine = in.nextLine().trim();
                    if (!itemsLine.isEmpty() && itemsLine.matches("\\d+")) {
                        itemsCollected = Integer.parseInt(itemsLine);
                    }
                }
            } else {
                // Not a score line, put it back by creating new scanner with remaining content
                String remaining = nextLine + "\n" + in.useDelimiter("\\A").next();
                in.close();
                in = new Scanner(remaining);
            }
        }

        // Read items and entities
        readItemsAndEntities(in, board, level, itemsCollected);

        in.close();
        level.setBoard(board);
        level.setTimeRemaining(timeRemaining);
        level.setScore(score);
        level.setItemsCollected(itemsCollected);
    }

    /**
     * Load a level from a save file (kept for compatibility).
     *
     * @param saveFilePath path to the save file
     * @return the loaded Level
     * @throws FileNotFoundException if file doesn't exist
     */
    public static Level loadFromSave(String saveFilePath) throws FileNotFoundException {
        Level level = new Level();
        loadLevel(saveFilePath, level);
        return level;
    }

    /**
     * Load the board structure (tiles with colors) from a scanner.
     *
     * @param in Scanner reading the file
     * @return 2D array of tiles
     */
    private static Tile[][] loadBoardStructure(Scanner in) {
        int width = in.nextInt();
        int height = in.nextInt();
        in.nextLine();

        Tile[][] board = new Tile[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                String tileToken = in.next();
                char[] tileChars = tileToken.toCharArray();
                Colour[] colours = new Colour[TILE_SQUARES];
                for (int i = 0; i < TILE_SQUARES; i++) {
                    colours[i] = charToColour(tileChars[i]);
                }
                board[y][x] = new Tile(null, colours);
            }
        }
        in.nextLine();
        return board;
    }

    /**
     * Helper method to convert character to Colour enum.
     *
     * @param c character of colour
     * @return Enum colour
     */
    private static Colour charToColour(char c) {
        return switch (c) {
            case 'R' -> Colour.RED;
            case 'G' -> Colour.GREEN;
            case 'Y' -> Colour.YELLOW;
            case 'B' -> Colour.BLUE;
            case 'C' -> Colour.CYAN;
            case 'M' -> Colour.MAGENTA;
            default -> null;
        };
    }

    /**
     * Read items and entities from the file.
     *
     * @param in             Scanner reading the file
     * @param board          The tile board to place items on
     * @param level          The level object to add entities to
     * @param itemsCollected Items collected (used for Door initialization)
     */
    private static void readItemsAndEntities(Scanner in, Tile[][] board, Level level, int itemsCollected) {
        int totalItems = itemsCollected;

        while (in.hasNext()) {
            String name = in.next();
            int x = in.nextInt();
            int y = in.nextInt();

            // Check if this is an entity
            if (isEntity(name)) {
                Entity entity = createEntity(name, x, y, in);
                if (entity != null) {
                    level.addEntity(entity);
                    board[y][x].setOccupant(entity);
                }
            } else {
                // It's an item
                Item item = createItem(name, x, y, in, totalItems);
                if (item != null) {
                    board[y][x].setItem(item);
                    if (isCollectable(item)) {
                        totalItems++;
                    }
                }
            }
        }
    }

    /**
     * Check if a name represents an entity.
     *
     * @param name The name to check
     * @return true if it's an entity
     */
    private static boolean isEntity(String name) {
        return name.equals("Player") || name.equals("player")
                || name.equals("FlyingAssassin")
                || name.equals("FloorFollowingThief")
                || name.equals("SmartThief");
    }

    /**
     * Create an entity from file data.
     *
     * @param name Entity type name
     * @param x    X coordinate
     * @param y    Y coordinate
     * @param in   Scanner to read additional data
     * @return Created entity
     */
    private static Entity createEntity(String name, int x, int y, Scanner in) {
        String directionToken = in.next();
        Direction direction = Direction.valueOf(directionToken);

        return switch (name) {
            case "player", "Player" -> new Player(x, y, direction);
            case "FlyingAssassin" -> new FlyingAssassin(x, y, direction);
            case "FloorFollowingThief" -> {
                String colourToken = in.next();
                Colour colour = Colour.valueOf(colourToken);
                yield new FloorFollowingThief(x, y, direction, colour);
            }
            case "SmartThief" -> new SmartThief(x, y, direction);
            default -> null;
        };
    }

    /**
     * Create an item from file data.
     *
     * @param name       Item type name
     * @param x          X coordinate
     * @param y          Y coordinate
     * @param in         Scanner to read additional data
     * @param totalItems Total collectables so far (for Door)
     * @return Created item
     */
    private static Item createItem(String name, int x, int y, Scanner in, int totalItems) {
        return switch (name) {
            case "SilverCoin", "GoldCoin", "Ruby", "Diamond" ->
                    Jewel.createFromName(name, new Coord(x, y));
            case "Clock" -> new Clock(new Coord(x, y), TIME_ADDED);
            case "Bomb" -> {
                // Check if bomb has countdown info (from save file)
                Bomb bomb = new Bomb(new Coord(x, y));
                if (in.hasNextInt()) {
                    int countdown = in.nextInt();
                    if (countdown >= 0) {
                        bomb.onInteraction(); // Arm the bomb
                        // Set countdown by calling tick until we reach desired value
                        while (bomb.getCountdown() > countdown) {
                            bomb.tick();
                        }
                    }
                }
                yield bomb;
            }
            case "Lever" -> {
                int leverType = in.nextInt();
                yield Lever.createFromType(leverType, new Coord(x, y));
            }
            case "Gate" -> {
                int gateType = in.nextInt();
                yield Gate.createFromType(gateType, new Coord(x, y));
            }
            case "Door" -> new Door(new Coord(x, y), totalItems);
            default -> null;
        };
    }

    /**
     * Check if an item is collectable.
     *
     * @param item The item to check
     * @return true if collectable
     */
    private static boolean isCollectable(Item item) {
        return item instanceof Jewel || item instanceof Clock || item instanceof Lever;
    }
}
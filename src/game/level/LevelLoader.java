package game.level;

import game.engine.Coord;
import game.entities.*;
import game.items.*;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

/**
 * Class to load levels into the Game.
 * @author Jacob Langley
 */
public class LevelLoader {
    private static final int TILE_SQUARES = 4;

    /**
     * Takes a filepath and level instance to load.
     * @param filePath path to either level file or save state
     * @param level instance of level - empty for save states
     * @throws FileNotFoundException If file not found don't crash
     */
    public static void loadLevel(String filePath, Level level)
            throws FileNotFoundException {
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

        int timeRemaining = in.nextInt();
        int score = 0;
        int itemsCollected = 0;

        if (filePath.contains("profile")) {
            score = in.nextInt();
            itemsCollected = in.nextInt();
        }

        readItemsAndEntities(in, board, level, itemsCollected);

        in.close();
        level.setBoard(board);
        level.setTimeRemaining(timeRemaining);
        level.setScore(score);
        level.setItemsCollected(itemsCollected);
    }

    /**
     * Instantiates new level and calls loadLevel to fill level.
     * @param saveFilePath filepath to the save state
     * @return populated level
     * @throws FileNotFoundException If file not found, don't crash
     */
    public static Level loadFromSave(String saveFilePath)
            throws FileNotFoundException {
        Level level = new Level();
        loadLevel(saveFilePath, level);
        return level;
    }

    /**
     * Uses the 2D array to fill in a board for the .
     * @param in Scanner used to read the file
     * @return Populated board for the level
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
     * Helper method to convert chars to the colour enumerated type.
     * @param c Char that is read to be converted
     * @return Enumerated type by char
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
     * Handles item and entities placement on the board by reading them in.
     * @param in Scanner used to read file
     * @param board 2D array used to represent the board
     * @param level Current instance of level
     * @param itemsCollected The amount of items colelcted by entities
     */
    private static void readItemsAndEntities(Scanner in, Tile[][] board,
                                             Level level, int itemsCollected) {
        int totalItems = itemsCollected;

        while (in.hasNext()) {
            String name = in.next();
            int x = in.nextInt();
            int y = in.nextInt();

            if (isEntity(name)) {
                Entity entity = createEntity(name, x, y, in);
                if (entity != null) {
                    level.addEntity(entity);
                    board[y][x].setOccupant(entity);
                }
            } else {
                Item item = createItem(name, x, y, in, totalItems);
                if (item != null) {
                    board[y][x].setItem(item);
                    if (item instanceof Collectable) {
                        totalItems++;
                    }
                }
            }
        }
    }

    /**
     * Helper method to find if a string that is read is an entity.
     * @param name Name read by the scanner to check
     * @return True or False depending on if string is an entity
     */
    private static boolean isEntity(String name) {
        return name.equals("Player") || name.equals("player")
                || name.equals("FlyingAssassin")
                || name.equals("FloorFollowingThief")
                || name.equals("SmartThief");
    }

    /**
     * Creates an entity given from the file input.
     * @param name Name of entity
     * @param x X coordinate of entity
     * @param y Y coordinate of entity
     * @param in Scanner used to read the file
     * @return Instance of the Entity created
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
     * Creates an item given from the file input.
     * @param name Name of the item
     * @param x X coordinate of the item
     * @param y Y coordinate of the item
     * @param in Scanner used to read the file
     * @param totalItems Total of all items in the file
     * @return Instance of the Item created
     */
    private static Item createItem(String name, int x, int y,
                                   Scanner in, int totalItems) {
        return switch (name) {
            case "SilverCoin", "GoldCoin", "Ruby", "Diamond" ->
                    Jewel.createFromName(name, new Coord(x, y));
            case "Clock" -> {
                int timeValue = in.nextInt();
                yield new Clock(new Coord(x, y), timeValue);
            }
            case "Bomb" -> {
                Bomb bomb = new Bomb(new Coord(x, y));
                if (in.hasNextInt()) {
                    int countdown = in.nextInt();
                    if (countdown >= 0) {
                        bomb.onInteraction();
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
            case "Door" -> {
                int requiredItems = in.hasNextInt() ? in.nextInt() : totalItems;
                yield new Door(new Coord(x, y), requiredItems);
            }
            default -> null;
        };
    }
}

package game.level;

import game.entities.*;
import game.items.*;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

/**
 * Handles loading level data from files.
 */
public class LevelLoader {
    private static final int TIME_ADDED = 30;
    private static final int TILE_SQUARES = 4;

    /**
     * Load a complete level from a file.
     * @param filePath path to the level file
     * @param level the Level object to populate
     * @throws FileNotFoundException if the level file doesn't exist
     */
    public static void loadLevel(String filePath, Level level) throws FileNotFoundException {
        Scanner in = new Scanner(new File(filePath));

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

        int timeRemaining = Integer.parseInt(in.nextLine());

        int score = 0;
        if (in.hasNextInt()) {
            score = in.nextInt();
            in.nextLine();
        }

        readItemsAndEntities(in, board, level);

        in.close();
        level.setBoard(board);
        level.setTimeRemaining(timeRemaining);
        level.setScore(score);
    }

    /**
     * Helper method to convert character to Colour enum.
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
     * Read items and entities from the level file.
     * @param in Scanner reading the file
     * @param board The tile board to place items on
     * @param level The level object to add entities to
     */
    private static void readItemsAndEntities(Scanner in, Tile[][] board, Level level) {
        int totalItems = 0;

        while (in.hasNext()) {
            String name = in.next();
            int x = in.nextInt();
            int y = in.nextInt();

            // Check if this is an entity
            if (name.equals("player")
                    || name.equals("FlyingAssassin")
                    || name.equals("FloorFollowingThief")
                    || name.equals("SmartThief")) {
                String directionToken = in.next();
                Direction direction = Direction.valueOf(directionToken);
                switch (name) {
                    case "player":
                        level.addEntity(new Player(x, y, direction));
                        break;
                    case "FlyingAssassin":
                        level.addEntity(new FlyingAssassin(x, y, direction));
                        break;
                    case "FloorFollowingThief":
                        String colourToken = in.next();
                        Colour colour = Colour.valueOf(colourToken);
                        level.addEntity(new FloorFollowingThief(x, y, direction, colour));
                        break;
                    default: // SmartThief
                        level.addEntity(new SmartThief(x, y, direction));
                        break;
                }
            } else {
                // It's an item
                switch (name) {
                    case "SilverCoin", "GoldCoin", "Ruby", "Diamond" -> {
                        board[y][x].setItem(Jewel.createFromName(name, new Coord(x, y)));
                        totalItems++;
                    }
                    case "Clock" -> {
                        board[y][x].setItem(new Clock(new Coord(x, y), TIME_ADDED));
                        totalItems++;
                    }
                    case "Bomb" -> board[y][x].setItem(new Bomb(new Coord(x, y)));
                    case "Lever" -> {
                        int leverType = in.nextInt();
                        board[y][x].setItem(Lever.createFromType(leverType, new Coord(x, y)));
                        totalItems++;
                    }
                    case "Gate" -> {
                        int gateType = in.nextInt();
                        board[y][x].setItem(Gate.createFromType(gateType, new Coord(x, y)));
                    }
                    default -> // Door
                            board[y][x].setItem(new Door(new Coord(x, y), totalItems));
                }
            }
        }
    }

    public static Level loadFromSave(String saveFilePath) throws FileNotFoundException {
        Scanner saveScanner = new Scanner(new File(saveFilePath));

        // Read saved state
        int score = Integer.parseInt(saveScanner.nextLine());
        int timeRemaining = Integer.parseInt(saveScanner.nextLine());
        int itemsCollected = Integer.parseInt(saveScanner.nextLine());

        // Get original level file
        String levelFileName = extractLevelFileName(saveFilePath);

        // Load base board structure
        Scanner levelScanner = new Scanner(new File(levelFileName));
        int width = levelScanner.nextInt();
        int height = levelScanner.nextInt();
        levelScanner.nextLine();

        Tile[][] board = new Tile[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                String tileToken = levelScanner.next();
                char[] tileChars = tileToken.toCharArray();
                Colour[] colours = new Colour[TILE_SQUARES];
                for (int i = 0; i < TILE_SQUARES; i++) {
                    colours[i] = charToColour(tileChars[i]);
                }
                board[y][x] = new Tile(null, colours);
            }
        }
        levelScanner.close();

        // Create level and set board
        Level level = new Level();
        level.setBoard(board);

        // Read entities
        while (saveScanner.hasNextLine()) {
            String line = saveScanner.nextLine().trim();
            if (line.equals("ENTITIES_END")) break;
            if (line.isEmpty()) continue;

            String[] parts = line.split(" ");
            String type = parts[0];
            int x = Integer.parseInt(parts[1]);
            int y = Integer.parseInt(parts[2]);
            Direction dir = Direction.valueOf(parts[3]);

            Entity entity = null;
            switch (type) {
                case "Player" -> entity = new Player(x, y, dir);
                case "FlyingAssassin" -> entity = new FlyingAssassin(x, y, dir);
                case "FloorFollowingThief" -> {
                    Colour colour = Colour.valueOf(parts[4]);
                    entity = new FloorFollowingThief(x, y, dir, colour);
                }
                case "SmartThief" -> entity = new SmartThief(x, y, dir);
            }

            // CRITICAL: Set the entity on the tile AND add to level
            if (entity != null) {
                level.addEntity(entity);
                board[y][x].setOccupant(entity);
            }
        }

        // Read items
        while (saveScanner.hasNextLine()) {
            String line = saveScanner.nextLine().trim();
            if (line.isEmpty()) continue;

            String[] parts = line.split(" ");
            String type = parts[0];
            int x = Integer.parseInt(parts[1]);
            int y = Integer.parseInt(parts[2]);

            switch (type) {
                case "SilverCoin", "GoldCoin", "Ruby", "Diamond" ->
                        board[y][x].setItem(Jewel.createFromName(type, new Coord(x, y)));
                case "Clock" ->
                        board[y][x].setItem(new Clock(new Coord(x, y), TIME_ADDED));
                case "Lever" -> {
                    int leverType = Integer.parseInt(parts[3]);
                    board[y][x].setItem(Lever.createFromType(leverType, new Coord(x, y)));
                }
                case "Gate" -> {
                    int gateType = Integer.parseInt(parts[3]);
                    board[y][x].setItem(Gate.createFromType(gateType, new Coord(x, y)));
                }
                case "Door" ->
                        board[y][x].setItem(new Door(new Coord(x, y), itemsCollected));
                case "Bomb" ->
                        board[y][x].setItem(new Bomb(new Coord(x, y)));
            }
        }

        saveScanner.close();

        level.setScore(score);
        level.setTimeRemaining(timeRemaining);
        level.setItemsCollected(itemsCollected);

        return level;
    }

    // ADD helper method
    private static String extractLevelFileName(String saveFilePath) {
        String[] parts = saveFilePath.split("_level");
        if (parts.length >= 2) {
            String levelNum = parts[1].split("_")[0];
            return "levels/Level" + levelNum + ".txt";
        }
        return "levels/Level1.txt";
    }
}
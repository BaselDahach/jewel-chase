package game.level;

import game.engine.Coord;
import game.entities.*;
import game.items.*;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class LevelLoader {
    private static final int TILE_SQUARES = 4;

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

        int timeRemaining = Integer.parseInt(in.nextLine().trim());

        int score = 0;
        int itemsCollected = 0;
        if (in.hasNextLine()) {
            String nextLine = in.nextLine().trim();
            if (!nextLine.isEmpty() && nextLine.matches("\\d+")) {
                score = Integer.parseInt(nextLine);
                if (in.hasNextLine()) {
                    String itemsLine = in.nextLine().trim();
                    if (!itemsLine.isEmpty() && itemsLine.matches("\\d+")) {
                        itemsCollected = Integer.parseInt(itemsLine);
                    }
                }
            } else {
                String remaining = nextLine + "\n" + in.useDelimiter("\\A").next();
                in.close();
                in = new Scanner(remaining);
            }
        }

        readItemsAndEntities(in, board, level, itemsCollected);

        in.close();
        level.setBoard(board);
        level.setTimeRemaining(timeRemaining);
        level.setScore(score);
        level.setItemsCollected(itemsCollected);
    }

    public static Level loadFromSave(String saveFilePath) throws FileNotFoundException {
        Level level = new Level();
        loadLevel(saveFilePath, level);
        return level;
    }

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

    private static void readItemsAndEntities(Scanner in, Tile[][] board, Level level, int itemsCollected) {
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
                    if (isCollectable(item)) {
                        totalItems++;
                    }
                }
            }
        }
    }

    private static boolean isEntity(String name) {
        return name.equals("Player") || name.equals("player")
                || name.equals("FlyingAssassin")
                || name.equals("FloorFollowingThief")
                || name.equals("SmartThief");
    }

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

    private static Item createItem(String name, int x, int y, Scanner in, int totalItems) {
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
            case "Door" -> new Door(new Coord(x, y), totalItems);
            default -> null;
        };
    }

    private static boolean isCollectable(Item item) {
        return item instanceof Jewel || item instanceof Clock || item instanceof Lever;
    }
}
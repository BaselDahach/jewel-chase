package game.level;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import game.entities.*;
import game.items.*;

/**
 * The class sets out a stage of the game using a 2D tile array and handles the win conditions
 * and score of the level.
 */
public class Level {
    private int score;
    private int timeRemaining;
    private final Tile[][] BOARD;
    private List<Entity> entities = new ArrayList<>();
    private int jewelsCollected = 0;
    private Boolean levelStatus;

    /**
     * Constructor to read the tiles from a file
     *
     * @param filePath Name of file in directory
     * @throws FileNotFoundException In case file is not found
     */
    public Level(String filePath) throws FileNotFoundException {
        Scanner in = new Scanner(new File(filePath));

        // Read width and height for board
        int width = in.nextInt();
        int height = in.nextInt();
        in.nextLine();

        // Max boundaries for board
        BOARD = new Tile[height][width];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                String tileToken = in.next();
                char[] tileChars = tileToken.toCharArray();
                Colour[] colours = new Colour[4];
                for (int i = 0; i < 4; i++) {
                    colours[i] = charToColour(tileChars[i]);
                }
                BOARD[y][x] = new Tile(null, colours);
            }
        }
        in.nextLine();

        timeRemaining = Integer.parseInt(in.nextLine());
        readItemsAndEntities(in);
        in.close();
    }

    /**
     * Helper method to make a character into our Colour enum to be painted on canvas
     *
     * @param c character of colour
     * @return Enum colour
     */
    private Colour charToColour(char c) {
        switch (c) {
            case 'R':
                return Colour.RED;
            case 'G':
                return Colour.GREEN;
            case 'Y':
                return Colour.YELLOW;
            case 'B':
                return Colour.BLUE;
            case 'C':
                return Colour.CYAN;
            case 'M':
                return Colour.MAGENTA;
            default:
                return null;
        }
    }

    /**
     * Takes in txt file and places items and entities on level according to position stored
     * @param in File containing list of Items/entities followed by location
     */
    private void readItemsAndEntities(Scanner in) {
        int totalJewels = 0;

        while (in.hasNextLine()) {
            String line = in.nextLine().trim();
            if (line.isEmpty()) continue;

            String[] parts = line.split(" ");
            if (parts.length < 3) continue; // Need at least name, x, y

            String name = parts[0];
            int x = Integer.parseInt(parts[1]);
            int y = Integer.parseInt(parts[2]);

            // Check if this is an entity
            if (name.equals("player") || name.equals("FlyingAssassin") ||
                    name.equals("FloorFollowingThief") || name.equals("SmartThief")) {

                if (parts.length < 4) continue; // Need direction
                String directionToken = parts[3];

                try {
                    Direction direction = Direction.valueOf(directionToken);

                    switch (name) {
                        case "player":
                            entities.add(new Player(x, y, direction));
                            break;
                        case "FlyingAssassin":
                            entities.add(new FlyingAssassin(x, y, direction));
                            break;
                        case "FloorFollowingThief":
                            if (parts.length < 5) continue; // Need colour too
                            Colour colour = Colour.valueOf(parts[4]);
                            entities.add(new FloorFollowingThief(x, y, direction, colour));
                            break;
                        case "SmartThief":
                            entities.add(new SmartThief(x, y, direction));
                            break;
                    }
                } catch (IllegalArgumentException e) {
                    // Skip invalid entity
                }
            } else {
                // It's an item
                switch (name) {
                    case "SilverCoin", "GoldCoin", "Ruby", "Diamond" -> {
                        BOARD[y][x].setItem(Jewel.createFromName(name, new Coord(x, y)));
                        totalJewels++;
                    }
                    case "Clock" ->
                            BOARD[y][x].setItem(new Clock(new Coord(x, y), 30));
                    case "Bomb" ->
                            BOARD[y][x].setItem(new Bomb(new Coord(x, y)));
                    case "Lever" -> {
                        if (parts.length < 4) continue;
                        int leverType = Integer.parseInt(parts[3]);
                        BOARD[y][x].setItem(Lever.createFromType(leverType, new Coord(x, y)));
                    }
                    case "Gate" -> {
                        if (parts.length < 4) continue;
                        int gateType = Integer.parseInt(parts[3]);
                        BOARD[y][x].setItem(Gate.createFromType(gateType, new Coord(x, y)));
                    }
                    case "Door" ->
                            BOARD[y][x].setItem(new Door(new Coord(x, y), totalJewels));
                }
            }
        }
    }

    /**
     * Check if a move from one position to another is valid
     * Searches for the first tile in the given direction that shares a color with the current tile
     * Wraps around edges if necessary
     *
     * @param current    Current position
     * @param directionX Direction x (-1 for left, 1 for right, 0 for vertical)
     * @param directionY Direction y (-1 for up, 1 for down, 0 for horizontal)
     * @return Coord of the next valid position, or null if none found
     */
    public Coord getValidCoord(Coord current, int directionX, int directionY) {
        Tile currentTile = BOARD[current.getY()][current.getX()];
        Colour[] currentColours = currentTile.getColours();

        return searchForMatchingTile(current, directionX, directionY, currentColours);
    }

    /**
     * Search for the next tile in a direction that shares a color with the given colors
     *
     * @param current       current position
     * @param directionX    Direction x (-1 for left and +1 for right)
     * @param directionY    Direction y (-1 for up and +1 for down)
     * @param targetColours Colors to match with
     * @return Coord of the next valid position, or null if none found
     */
    private Coord searchForMatchingTile(Coord current, int directionX, int directionY, Colour[] targetColours) {
        int boardWidth = BOARD[0].length;
        int boardHeight = BOARD.length;

        int targetX = current.getX();
        int targetY = current.getY();

        // Search until we loop back to starting position
        do {
            // Move to next tile
            targetX += directionX;
            targetY += directionY;

            // Wrap around by adding width and height to our target cords, to ensure that modulo will be positive
            targetX = (targetX + boardWidth) % boardWidth;
            targetY = (targetY + boardHeight) % boardHeight;

            // check if the target tile shares a common colour before finally moving
            if (BOARD[targetY][targetX].hasCommonColour(targetColours)) {
                return new Coord(targetX, targetY);
            }
        } while (!(targetX == current.getX() && targetY == current.getY()));
        return null;
    }

    public Tile[][] getBOARD() {
        return BOARD;
    }

    /**
     * Move a ground mover (player or thief) and handle item collection
     */
    public void moveGroundMover(GroundMover groundMover, Coord newPos) {
        // Get valid coordinate based on color matching (this handles wrapping)
        Coord validPos = getValidCoord(groundMover.getPosition(),
                newPos.getX() - groundMover.getPosition().getX(),
                newPos.getY() - groundMover.getPosition().getY());

        if (validPos == null) {
            return; // No valid move found
        }

        // NOW check if the valid position has a blocking item
        Tile targetTile = BOARD[validPos.getY()][validPos.getX()];
        Item item = targetTile.getItem();

        if (item instanceof Gate || item instanceof Bomb) {
            return; // Blocked by gate or bomb
        }

        // Check Door for win/loss condition
        if (item instanceof Door door && door.onInteraction()) {
            levelStatus = (groundMover instanceof Player); // true if player, false otherwise
        }

        // Move the entity
        groundMover.setPosition(validPos);

        // Handle item interaction
        if (item instanceof Collectable) {
            handleItemInteraction(groundMover, BOARD[validPos.getY()][validPos.getX()]);
            checkAllDoors();
        }
        triggerNeighboringBombs(validPos);
    }

    /**
     * Handle interaction between entity and items on a tile
     */
    private void handleItemInteraction(GroundMover entity, Tile tile) {
        Item item = tile.getItem();

        if (entity instanceof Player) {
            handlePlayerCollection(item, tile);
        } else {
            handleThiefCollection(item, tile);
        }
    }

    /**
     * Handle player collecting items
     */
    private void handlePlayerCollection(Item item, Tile tile) {
        if (item instanceof Jewel) {
            score += item.getValue();
            jewelsCollected++;
        } else if (item instanceof Clock) {
            addTime(item.getValue());
        } else if (item instanceof Lever) {
            removeGatesOfType(item.getValue());
        }
        tile.removeItem();
    }

    /**
     * Handle thief collecting items
     */
    private void handleThiefCollection(Item item, Tile tile) {
        if (item instanceof Jewel) {
            jewelsCollected++;
        } else if (item instanceof Clock) {
            addTime(-item.getValue()); // Remove time
        } else if (item instanceof Lever) {
            removeGatesOfType(item.getValue());
        }
        tile.removeItem();
    }

    /**
     * Remove all gates of a specific type from the board
     */
    private void removeGatesOfType(int gateType) {
        for (int y = 0; y < BOARD.length; y++) {
            for (int x = 0; x < BOARD[y].length; x++) {
                Item item = BOARD[y][x].getItem();
                if (item instanceof Gate gate) {
                    if (gate.getGateType() == gateType) {
                        BOARD[y][x].removeItem();
                    }
                }
            }
        }
    }

    /**
     * check to open all doors
     */
    private void checkAllDoors() {
        for (int y = 0; y < BOARD.length; y++) {
            for (int x = 0; x < BOARD[y].length; x++) {
                Item item = BOARD[y][x].getItem();
                if (item instanceof Door) {
                    ((Door) item).checkOpen(jewelsCollected);
                }
            }
        }
    }

    private void triggerNeighboringBombs(Coord pos) {
        int[][] neighbors = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};

        for (int[] offset : neighbors) {
            int nx = pos.getX() + offset[0];
            int ny = pos.getY() + offset[1];

            if (nx >= 0 && nx < BOARD[0].length && ny >= 0 && ny < BOARD.length) {
                Item item = BOARD[ny][nx].getItem();
                if (item instanceof Bomb bomb && !bomb.isArmed()) {
                    bomb.onInteraction(); // Arms the bomb
                }
            }
        }
    }

    private void detonateBomb(Coord bombPos) {
        int x = bombPos.getX();
        int y = bombPos.getY();

        // Destroy items horizontally
        for (int col = 0; col < BOARD[0].length; col++) {
            if (BOARD[y][col].hasItem()) {
                BOARD[y][col].removeItem();
            }
        }

        // Destroy items vertically
        for (int row = 0; row < BOARD.length; row++) {
            if (BOARD[row][x].hasItem()) {
                BOARD[row][x].removeItem();
            }
        }
    }

    public void tickAllBombs() {
        for (int y = 0; y < BOARD.length; y++) {
            for (int x = 0; x < BOARD[y].length; x++) {
                Item item = BOARD[y][x].getItem();
                if (item instanceof Bomb bomb && bomb.isArmed()) {
                    bomb.tick();
                    if (bomb.getCountdown() == -1) {  // Wait until -1 to detonate
                        detonateBomb(new Coord(x, y));
                    }
                }
            }
        }
    }

    public int getScore() { return score; }

    public int getWidth() {
        return BOARD[0].length;
    }

    public int getHeight() {
        return BOARD.length;
    }

    public List<Entity> getEntities() {
        return entities;
    }

    public void addTime(int seconds) {
        timeRemaining += seconds;
    }

    public int getTimeRemaining() {
        return timeRemaining;
    }

    public Boolean getLevelStatus() {
        return levelStatus;
    }

    public void decrementTime() {
        if (timeRemaining > 0) {
            timeRemaining--;
        } else {
            levelStatus = false;
        }
        tickAllBombs();
    }
}

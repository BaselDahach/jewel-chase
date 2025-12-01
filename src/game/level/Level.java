package game.level;

import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import game.entities.*;
import game.items.*;

/**
 * The class sets out a stage of the game using a 2D tile array.
 * handles the win condition,
 * timer, and score of the level.
 */
public class Level {
    private static final int TIME_ADDED = 30;

    private int score;
    private int timeRemaining;
    private Tile[][] board;
    private final List<Entity> entities = new ArrayList<>();
    private int itemsCollected = 0;
    private Boolean levelStatus;

    /**
     * Constructor to read the tiles from a file using LevelLoader.
     * @param filePath Name of file in directory
     * @throws FileNotFoundException In case file is not found
     */
    public Level(final String filePath) throws FileNotFoundException {
        LevelLoader.loadLevel(filePath, this);
        this.itemsCollected = 0;
    }

    /**
     * Overloaded constructor for loading saves
     */
    public Level() {}

    /**
     * Helper method to make a character into our Colour enum,
     * to then be painted on canvas.
     * @param c character of colour
     * @return Enum colour
     */
    private Colour charToColour(final char c) {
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
     * Takes in txt file and places items and entities on level,
     * according to position stored.
     * @param in File containing list of Items/entities followed by location
     */
    private void readItemsAndEntities(final Scanner in) {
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
                        entities.add(new Player(x, y, direction));
                        break;
                    case "FlyingAssassin":
                        entities.add(new FlyingAssassin(x, y, direction));
                        break;
                    case "FloorFollowingThief":
                        String colourToken = in.next();
                        Colour colour = Colour.valueOf(colourToken);
                        entities.add(new FloorFollowingThief(x, y,
                                direction, colour));
                        break;
                    // changed case "SmartThief" to satisfy checkstyle
                    default:
                        entities.add(new SmartThief(x, y, direction));
                        break;
                }
            } else {
                // It's an item
                switch (name) {
                    case "SilverCoin", "GoldCoin", "Ruby", "Diamond" -> {
                        board[y][x].setItem(Jewel.createFromName(
                                name, new Coord(x, y)));
                        totalItems++;
                    }
                    case "Clock" -> {
                        board[y][x].setItem(new Clock(
                                new Coord(x, y), TIME_ADDED));
                        totalItems++;
                    }
                    case "Bomb" -> board[y][x].setItem(new Bomb(
                            new Coord(x, y)));
                    case "Lever" -> {
                        int leverType = in.nextInt();
                        board[y][x].setItem(Lever.createFromType(
                                leverType, new Coord(x, y)));
                        totalItems++;
                    }
                    case "Gate" -> {
                        int gateType = in.nextInt();
                        board[y][x].setItem(Gate.createFromType(
                                gateType, new Coord(x, y)));
                    }
                    // changed case "Door" to satisfy checkstyle
                    default -> board[y][x].setItem(new Door(
                            new Coord(x, y), totalItems));
                }
            }
        }
    }

    /**
     * Check if a move from one position to another is valid.
     * Searches for the first tile in the given direction that shares a color
     * Wraps around edges if necessary
     * @param currentPos Current position
     * @param targetPos Intended target position
     * @return Coord of the next valid position, or null if none found
     * @param groundMover Entity that is moving
     */
    public Coord getValidCoord(final Coord currentPos, final Coord targetPos,
                               final GroundMover groundMover) {
        Tile currentTile = board[currentPos.getY()][currentPos.getX()];
        Colour[] currentColours = currentTile.getColours();
        if (groundMover instanceof FloorFollowingThief) {
            currentColours = new Colour[]{((FloorFollowingThief)
                    groundMover).getCOLOUR()};
        }

        int directionX = targetPos.getX() - currentPos.getX();
        int directionY = targetPos.getY() - currentPos.getY();

        return searchForMatchingTile(currentPos, directionX,
                directionY, currentColours);
    }

    /**
     * Search for the next tile in a direction,
     * that shares a color with the given colors.
     * @param current       current position
     * @param directionX    Direction x (-1 for left and +1 for right)
     * @param directionY    Direction y (-1 for up and +1 for down)
     * @param targetColours Colors to match with
     * @return Coord of the next valid position, or null if none found
     */
    private Coord searchForMatchingTile(final Coord current,
                                        final int directionX,
                                        final int directionY,
                                        final Colour[] targetColours) {
        int boardWidth = board[0].length;
        int boardHeight = board.length;

        int targetX = current.getX();
        int targetY = current.getY();

        // Search until we loop back to starting position
        do {
            // Move to next tile
            targetX += directionX;
            targetY += directionY;

            // Prevent walking off edge
            if (targetX >= boardWidth  || targetX < 0
                    || targetY >= boardHeight || targetY < 0) {
                return null;
            }
            // check if the target tile shares a common colour before moving
            if (board[targetY][targetX].hasCommonColour(targetColours)) {
                return new Coord(targetX, targetY);
            }
        } while (!(targetX == current.getX() && targetY == current.getY()));
        return null;
    }

    /**
     * Move a ground mover (player or thief) and handle item collection.
     * @param groundMover Ground moving entity to move
     * @param newPos position Entity wishes to move to
     */
    public void moveGroundMover(final GroundMover groundMover,
                                final Coord newPos) {
        Coord currentPos = groundMover.getPosition();
        Coord validPos = getValidCoord(currentPos, newPos, groundMover);
        if (validPos == null) {
            return; // No valid move found
        }

        Tile targetTile = board[validPos.getY()][validPos.getX()];
        Item item = targetTile.getItem();
        Entity occupant = targetTile.getOccupant();

        // Check tile inhabitants
        if (occupant != null && !(occupant instanceof FlyingAssassin)
                // if occupied by a GroundMover
            || item instanceof Gate || item instanceof Bomb) {
            // or tile has a gate or bomb
            return; // block movement
        } else if (item instanceof Door door && door.onInteraction()) {
            // CHECK WIN CONDITION AND DOOR
            levelStatus = (groundMover instanceof Player);
            // True if player (win), false otherwise (lose)
        }

        // Move the entity
        board[currentPos.getY()][currentPos.getX()].setOccupant(null);
        groundMover.setPosition(validPos);
        targetTile.setOccupant(groundMover);

        // Check for flying assassin
        if (occupant instanceof FlyingAssassin) {
            entities.remove(groundMover); // Kill
            return;
        }

        // Handle item interaction
        if (item instanceof Collectable) {
            handleItemInteraction(groundMover, targetTile);
            checkAllDoors();
        }
        triggerNeighboringBombs(validPos);
    }

    /**
     * Handle interaction between entity and items on a tile.
     * @param entity Entity picking up the item
     * @param tile Tile with item to be collected
     */
    private void handleItemInteraction(final GroundMover entity,
                                       final Tile tile) {
        Item item = tile.getItem();

        if (entity instanceof Player) {
            handlePlayerCollection(item, tile);
        } else {
            handleThiefCollection(item, tile);
        }
    }

    /**
     * Handle player collecting items.
     * @param item Collectible item type
     * @param tile tile containing the item
     */
    private void handlePlayerCollection(final Item item, final Tile tile) {
        if (item instanceof Jewel) {
            score += item.getValue();
        } else if (item instanceof Clock) {
            addTime(item.getValue());
        } else if (item instanceof Lever) {
            removeGatesOfType(item.getValue());
        }
        itemsCollected++;
        tile.removeItem();
    }

    /**
     * Handle thief collecting items.
     * @param item Collectible item type
     * @param tile tile containing the item
     */
    private void handleThiefCollection(final Item item, final Tile tile) {
        if (item instanceof Clock) {
            addTime(-item.getValue()); // Remove time
        } else if (item instanceof Lever) {
            removeGatesOfType(item.getValue());
        }
        itemsCollected++;
        tile.removeItem();
    }

    /**
     * Remove all gates of a specific type from the board.
     * @param gateType Gate colour to be removed (0 or 1)
     */
    private void removeGatesOfType(final int gateType) {
        for (int y = 0; y < board.length; y++) {
            for (int x = 0; x < board[y].length; x++) {
                Item item = board[y][x].getItem();
                if (item instanceof Gate gate) {
                    if (gate.getGateType() == gateType) {
                        board[y][x].removeItem();
                    }
                }
            }
        }
    }

    /**
     * check to open all doors.
     */
    private void checkAllDoors() {
        for (int y = 0; y < board.length; y++) {
            for (int x = 0; x < board[y].length; x++) {
                Item item = board[y][x].getItem();
                if (item instanceof Door) {
                    ((Door) item).checkOpen(itemsCollected);
                }
            }
        }
    }

    /**
     * Trigger all neighboring bombs each time a GroundMover commits a move.
     * @param pos of player
     */
    private void triggerNeighboringBombs(final Coord pos) {
        int[][] neighbors = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};

        for (int[] offset : neighbors) {
            int nx = pos.getX() + offset[0];
            int ny = pos.getY() + offset[1];

            if (nx >= 0 && nx < board[0].length
                    && ny >= 0 && ny < board.length) {
                Item item = board[ny][nx].getItem();
                if (item instanceof Bomb bomb && !bomb.isArmed()) {
                    bomb.onInteraction(); // Arms the bomb
                }
            }
        }
    }

    /**
     * Remove all items in horizontal and vertical range,
     * trigger any bombs in the way too.
     * @param bombPos Position of bomb
     */
    private void detonateBomb(final Coord bombPos) {
        int x = bombPos.getX();
        int y = bombPos.getY();

        // Destroy items horizontally
        for (int col = 0; col < board[0].length; col++) {
            if (board[y][col].hasItem()) {
                Item item = board[y][col].getItem();
                if (item instanceof Collectable) {
                    board[y][col].removeItem();
                    itemsCollected++;
                } else if (item instanceof Bomb) {
                    ((Bomb) item).onInteraction();
                }
            }
        }

        // Destroy items vertically
        for (int row = 0; row < board.length; row++) {
            if (board[row][x].hasItem()) {
                Item item = board[row][x].getItem();
                if (item instanceof Collectable) {
                    board[row][x].removeItem();
                    itemsCollected++;
                } else if (item instanceof Bomb) {
                    ((Bomb) item).onInteraction();
                }
            }
        }
    }

    /**
     * tick the timer of all armed bombs as the game's timer ticks.
     */
    public void tickAllBombs() {
        for (int y = 0; y < board.length; y++) {
            for (int x = 0; x < board[y].length; x++) {
                Item item = board[y][x].getItem();
                if (item instanceof Bomb bomb
                        && bomb.isArmed()) {
                    bomb.tick();
                    if (bomb.getCountdown() == 0) {  // Detonate at 0
                        detonateBomb(new Coord(x, y));
                    } else if (bomb.getCountdown() == -1) {
                        // Remove after explosion shown
                        board[y][x].removeItem();
                    }
                }
            }
        }
    }


    /**
     * Gets score.
     *
     * @return the score
     */
    public int getScore() {
        return score;
    }

    /**
     * Gets width.
     *
     * @return the width
     */
    public int getWidth() {
        return board[0].length;
    }

    /**
     * Gets height.
     *
     * @return the height
     */
    public int getHeight() {
        return board.length;
    }

    /**
     * Gets list of entities in level.
     *
     * @return the entities
     */
    public List<Entity> getEntities() {
        return entities;
    }

    /**
     * Add time.
     *
     * @param seconds the seconds
     */
    public void addTime(final int seconds) {
        timeRemaining += seconds;
    }

    /**
     * Gets time remaining.
     *
     * @return the time remaining
     */
    public int getTimeRemaining() {
        return timeRemaining;
    }

    /**
     * Gets level status.
     *
     * @return the level status
     */
    public Boolean getLevelStatus() {
        return levelStatus;
    }

    /**
     * Get the 2D board.
     *
     * @return the tile[][] array
     */
    public Tile[][] getBoard() {
        return board;
    }

    /**
     * Decrement time, and when timer hits 0 then player loses.
     * Tick all bombs with each passing second.
     */
    public void decrementTime() {
        if (timeRemaining > 0) {
            timeRemaining--;
        } else {
            levelStatus = false;
        }
        tickAllBombs();
    }


    /**
     * Sets level status to either won or lost based on booleans.
     *
     * @param levelStatus the level status
     */
    public void setLevelStatus(final Boolean levelStatus) {
        this.levelStatus = levelStatus;
    }

    /**
     * Get the tile at a specific position.
     * @param x X coordinate
     * @param y Y coordinate
     * @return The tile at the given position
     */
    public Tile getTile(int x, int y) {
        return board[y][x];
    }

    /**
     * Set the board (called by LevelLoader).
     * @param board the tile board
     */
    public void setBoard(Tile[][] board) {
        this.board = board;
    }

    /**
     * Set time remaining (called by LevelLoader).
     * @param time time in seconds
     */
    public void setTimeRemaining(int time) {
        this.timeRemaining = time;
    }

    /**
     * Add an entity (called by LevelLoader).
     * @param entity entity to add
     */
    public void addEntity(Entity entity) {
        this.entities.add(entity);
    }

    /**
     * Set the score (called by LevelLoader).
     * @param score initial score
     */
    void setScore(int score) {
        this.score = score;
    }

    public void saveGameState(String saveFilePath) {
        try {
            PrintWriter out = new PrintWriter(saveFilePath);

            out.println(score);
            out.println(timeRemaining);
            out.println(itemsCollected);

            // Save entities
            for (Entity entity : entities) {
                String type = entity.getClass().getSimpleName();
                int x = entity.getPosition().getX();
                int y = entity.getPosition().getY();
                Direction dir = null;

                if (entity instanceof Player) dir = ((Player) entity).getCurrentDirection();
                else if (entity instanceof FlyingAssassin) dir = ((FlyingAssassin) entity).getCurrentDirection();
                else if (entity instanceof FloorFollowingThief) dir = ((FloorFollowingThief) entity).getCurrentDirection();
                else if (entity instanceof SmartThief) dir = ((SmartThief) entity).getCurrentDirection();

                if (entity instanceof FloorFollowingThief) {
                    out.println(type + " " + x + " " + y + " " + dir + " " + ((FloorFollowingThief) entity).getCOLOUR());
                } else {
                    out.println(type + " " + x + " " + y + " " + dir);
                }
            }
            out.println("ENTITIES_END");

            // Save items
            for (int y = 0; y < board.length; y++) {
                for (int x = 0; x < board[y].length; x++) {
                    Item item = board[y][x].getItem();
                    if (item != null) {
                        String type = item.getClass().getSimpleName();
                        if (item instanceof Lever) {
                            out.println(type + " " + x + " " + y + " " + item.getValue());
                        } else if (item instanceof Gate) {
                            out.println(type + " " + x + " " + y + " " + ((Gate) item).getGateType());
                        } else {
                            out.println(type + " " + x + " " + y);
                        }
                    }
                }
            }

            out.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public int getItemsCollected() {
        return itemsCollected;
    }

    public void setItemsCollected(int count) {
        this.itemsCollected = count;
    }
}



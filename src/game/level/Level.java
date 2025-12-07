package game.level;

import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import game.engine.Coord;
import game.engine.SoundPlayer;
import game.entities.*;
import game.items.*;

/**
 * This represents a game level that includes tiles, entities,
 * items and the overall game state.
 * It manages the logic of the level which includes the movement,
 * item collection and the management of the game state.
 * @author Basel Dahach
 */
public class Level {
    private static final int TIME_ADDED = 30;
    private static final int SILVER_COIN_VALUE = 5;
    private static final int GOLD_COIN_VALUE = 10;
    private static final int RUBY_VALUE = 25;
    private static final int DIAMOND_VALUE = 50;

    private int score;
    private int timeRemaining;
    private Tile[][] board;
    private final List<Entity> entities = new ArrayList<>();
    private int itemsCollected = 0;
    private Boolean levelStatus;
    private final SoundPlayer SOUND = SoundPlayer.getInstance();

    /**
     * Constructs a level by loading from a file.
     * @param filePath the path to the level file
     * @throws FileNotFoundException if the level file cannot be found
     */
    public Level(final String filePath) throws FileNotFoundException {
        LevelLoader.loadLevel(filePath, this);
        this.itemsCollected = 0;
    }

    /**
     * Default constructor for creating empty levels.
     */
    public Level() {

    }

    /**
     * Converts a Colour enum value to its character representation.
     * @param colour the colour to convert
     * @return the character representation of the colour
     */
    private char colourToChar(Colour colour) {
        return switch (colour) {
            case RED -> 'R';
            case GREEN -> 'G';
            case YELLOW -> 'Y';
            case BLUE -> 'B';
            case CYAN -> 'C';
            case MAGENTA -> 'M';
        };
    }

    /**
     * Gets a valid coord for movement based on the tile colours.
     * @param currentPos the current position
     * @param targetPos the target position
     * @param groundMover entity attempting to move
     * @return a valid coordinate to move to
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
     * Searches for tiles with matching colours in a given direction.
     * @param current starting position
     * @param directionX the x direction to search
     * @param directionY the y direction to search
     * @param targetColours colours to match
     * @return a matching coordinate or null if none found
     */
    private Coord searchForMatchingTile(final Coord current,
                                        final int directionX,
                                        final int directionY,
                                        final Colour[] targetColours) {
        int boardWidth = board[0].length;
        int boardHeight = board.length;

        int targetX = current.getX();
        int targetY = current.getY();

        do {
            targetX += directionX;
            targetY += directionY;

            if (targetX >= boardWidth  || targetX < 0
                    || targetY >= boardHeight || targetY < 0) {
                return null;
            }
            if (board[targetY][targetX].hasCommonColour(targetColours)) {
                return new Coord(targetX, targetY);
            }
        } while (!(targetX == current.getX() && targetY == current.getY()));
        return null;
    }

    /**
     * Moves a groundmover to a new position if valid.
     * @param groundMover entity to move
     * @param newPos the desired new position
     */
    public void moveGroundMover(final GroundMover groundMover,
                                final Coord newPos) {
        Coord currentPos = groundMover.getPosition();
        Coord validPos = getValidCoord(currentPos, newPos, groundMover);
        if (validPos == null) {
            return;
        }

        Tile targetTile = board[validPos.getY()][validPos.getX()];
        Item item = targetTile.getItem();
        Entity occupant = targetTile.getOccupant();

        if (occupant != null && !(occupant instanceof FlyingAssassin)
                || item instanceof Gate || item instanceof Bomb) {
            return;
        } else if (item instanceof Door door && door.onInteraction()) {
            SOUND.playSound("gate_door_open");
            levelStatus = (groundMover instanceof Player);
        }

        board[currentPos.getY()][currentPos.getX()].setOccupant(null);
        groundMover.setPosition(validPos);
        targetTile.setOccupant(groundMover);

        if (occupant instanceof FlyingAssassin) {
            SOUND.playSound("entity_die");
            entities.remove(groundMover);
            return;
        }

        if (item instanceof Collectable) {
            handleItemInteraction(groundMover, targetTile);
            checkAllDoors();
        }
        triggerNeighbouringBombs(validPos);
    }

    /**
     * Handles the interaction between an entity and an item.
     * @param entity the interacting entity
     * @param tile the tile containing the item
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
     * Handles item collection by player.
     * @param item the item being collected
     * @param tile the tile containing the item
     */
    private void handlePlayerCollection(final Item item, final Tile tile) {
        if (item instanceof Jewel) {
            SOUND.playSound("jewel_collect");
            score += item.getValue();
        } else if (item instanceof Clock) {
            SOUND.playSound("clock_collect");
            addTime(item.getValue());
        } else if (item instanceof Lever) {
            removeGatesOfType(item.getValue());
        }
        itemsCollected++;
        tile.removeItem();
    }

    /**
     * Handles item collection by a thief.
     * @param item the item being collected
     * @param tile the tile containing the item
     */
    private void handleThiefCollection(final Item item, final Tile tile) {
        SOUND.playSound("entity_collect");
        if (item instanceof Clock) {
            addTime(-item.getValue());
        } else if (item instanceof Lever) {
            removeGatesOfType(item.getValue());
        }
        itemsCollected++;
        tile.removeItem();
    }

    /**
     * Removes gates of a specific type from the board.
     * @param gateType the type of gate to remove
     */
    private void removeGatesOfType(final int gateType) {
        boolean gateRemoved = false;
        for (int y = 0; y < board.length; y++) {
            for (int x = 0; x < board[y].length; x++) {
                Item item = board[y][x].getItem();
                if (item instanceof Gate gate) {
                    if (gate.getGateType() == gateType) {
                        board[y][x].removeItem();
                        gateRemoved = true;
                    }
                }
            }
        }
        if (gateRemoved) {
            SOUND.playSound("gate_door_open");
        }
    }

    /**
     * Checks the doors to see if it should open.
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
     * Triggers bombs in neighbouring tiles.
     * @param pos the position to check around
     */
    private void triggerNeighbouringBombs(final Coord pos) {
        int[][] neighbours = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};

        for (int[] offset : neighbours) {
            int nx = pos.getX() + offset[0];
            int ny = pos.getY() + offset[1];

            if (nx >= 0 && nx < board[0].length
                    && ny >= 0 && ny < board.length) {
                Item item = board[ny][nx].getItem();
                if (item instanceof Bomb bomb && !bomb.isArmed()) {
                    bomb.onInteraction();
                    bomb.tick();
                }
            }
        }
    }

    /**
     * Detonates a bomb at the specified position.
     * @param bombPos position of the bomb
     */
    private void detonateBomb(final Coord bombPos) {
        SOUND.playSound("bomb_explode");
        int x = bombPos.getX();
        int y = bombPos.getY();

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
        checkAllDoors();
    }

    /**
     * Advances the countdown for all armed bombs.
     */
    public void tickAllBombs() {
        for (int y = 0; y < board.length; y++) {
            for (int x = 0; x < board[y].length; x++) {
                Item item = board[y][x].getItem();
                if (item instanceof Bomb bomb && bomb.isArmed()) {
                    if (bomb.getCountdown() > 0 && bomb.getCountdown() <= 3) {
                        SOUND.playSound("bomb_tick");
                    }
                    bomb.tick();
                    if (bomb.getCountdown() == 0) {
                        detonateBomb(new Coord(x, y));
                    } else if (bomb.getCountdown() == -1) {
                        board[y][x].removeItem();
                    }
                }
            }
        }
    }

    /**
     * Gets current score.
     * @return the current score
     */
    public int getScore() {
        return score;
    }

    /**
     * Gets board width.
     * @return the width of the board
     */
    public int getWidth() {
        return board[0].length;
    }

    /**
     * Gets board height.
     * @return the height of the board
     */
    public int getHeight() {
        return board.length;
    }

    /**
     * Gets all entities in the level.
     * @return a list of the entities
     */
    public List<Entity> getEntities() {
        return entities;
    }

    /**
     * Adds time to the remaining time.
     * @param seconds the number of seconds to add
     */
    public void addTime(final int seconds) {
        timeRemaining += seconds;
    }

    /**
     * Gets remaining time.
     * @return the remaining time
     */
    public int getTimeRemaining() {
        return timeRemaining;
    }

    /**
     * Gets the level status.
     * @return true if won or false if lost or null if ongoing
     */
    public Boolean getLevelStatus() {
        return levelStatus;
    }

    /**
     * Gets the game board.
     * @return the 2D array of tiles
     */
    public Tile[][] getBoard() {
        return board;
    }

    /**
     * Decrements the remaining time.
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
     * Sets the level status.
     * @param levelStatus the new level status
     */
    public void setLevelStatus(final Boolean levelStatus) {
        this.levelStatus = levelStatus;
    }

    /**
     * Gets a tile at the specified coordinates.
     * @param x the x coordinate
     * @param y the y coordinate
     * @return the tile at (x,y)
     */
    public Tile getTile(int x, int y) {
        return board[y][x];
    }

    /**
     * Sets the game board.
     * @param board the new game board
     */
    public void setBoard(Tile[][] board) {
        this.board = board;
    }

    /**
     * Sets the remaining time.
     * @param time the new remaining time
     */
    public void setTimeRemaining(int time) {
        this.timeRemaining = time;
    }

    /**
     * Adds an entity to the level.
     * @param entity the entity to add
     */
    public void addEntity(Entity entity) {
        this.entities.add(entity);
    }

    /**
     * Sets current score.
     * @param score the new score
     */
    void setScore(int score) {
        this.score = score;
    }

    /**
     * Saves current game state to a file.
     * @param saveFilePath the path to save the file
     */
    public void saveGameState(String saveFilePath) {
        try {
            String[] levelName = saveFilePath.split("_");
            PrintWriter out = new PrintWriter(saveFilePath);

            out.println(levelName[1]);

            out.println(timeRemaining);
            out.println(score);
            out.println(itemsCollected);

            saveEntities(out);
            saveItems(out);

            out.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Saves all entities to the file using the provided writer.
     * @param out the PrintWriter for output
     */
    private void saveEntities(PrintWriter out) {
        for (Entity entity : entities) {
            String type = entity.getClass().getSimpleName();
            int x = entity.getPosition().getX();
            int y = entity.getPosition().getY();
            Direction dir = null;

            if (entity instanceof Player) {
                dir = ((Player) entity).getCurrentDirection();
            } else if (entity instanceof FlyingAssassin) {
                dir = ((FlyingAssassin) entity).getCurrentDirection();
            } else if (entity instanceof FloorFollowingThief) {
                dir = ((FloorFollowingThief) entity).getCurrentDirection();
            } else if (entity instanceof SmartThief) {
                dir = ((SmartThief) entity).getCurrentDirection();
            }

            if (entity instanceof FloorFollowingThief) {
                out.println(type + " " + x + " " + y + " " + dir + " "
                        + ((FloorFollowingThief) entity).getCOLOUR());
            } else {
                out.println(type + " " + x + " " + y + " " + dir);
            }
        }
    }

    /**
     * Saves all items on the board.
     * @param out the PrintWriter for output
     */
    private void saveItems(PrintWriter out) {
        for (int y = 0; y < board.length; y++) {
            for (int x = 0; x < board[y].length; x++) {
                Item item = board[y][x].getItem();
                if (item != null) {
                    saveItem(out, item, x, y);
                }
            }
        }
    }

    /**
     * Saves a single item.
     * @param out the PrintWriter for output
     * @param item the item to save
     * @param x the x coordinate
     * @param y the y coordinate
     */
    private void saveItem(PrintWriter out, Item item, int x, int y) {
        String type;

        if (item instanceof Jewel) {
            type = switch (item.getValue()) {
                case SILVER_COIN_VALUE -> "SilverCoin";
                case GOLD_COIN_VALUE -> "GoldCoin";
                case RUBY_VALUE -> "Ruby";
                case DIAMOND_VALUE -> "Diamond";
                default -> "Jewel";
            };
        } else {
            type = item.getClass().getSimpleName();
        }

        if (item instanceof Clock) {
            out.println(type + " " + x + " " + y + " " + item.getValue());
        } else if (item instanceof Lever) {
            out.println(type + " " + x + " " + y + " " + item.getValue());
        } else if (item instanceof Gate) {
            out.println(type + " " + x + " " + y + " "
                    + ((Gate) item).getGateType());
        } else if (item instanceof Door) {
            Door door = (Door) item;
            out.println(type + " " + x + " " + y + " " + door.getValue());
        } else if (item instanceof Bomb) {
            Bomb bomb = (Bomb) item;
            if (bomb.isArmed()) {
                out.println(type + " " + x + " " + y + " "
                        + bomb.getCountdown());
            } else {
                out.println(type + " " + x + " " + y);
            }
        } else {
            out.println(type + " " + x + " " + y);
        }
    }

    /**
     * Sets item collected count.
     * @param count new items collected count
     */
    public void setItemsCollected(int count) {
        this.itemsCollected = count;
    }
}
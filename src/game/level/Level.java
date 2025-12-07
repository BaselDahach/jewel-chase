package game.level;

import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import game.engine.Coord;
import game.engine.SoundPlayer;
import game.entities.*;
import game.items.*;

public class Level {
    private static final int TIME_ADDED = 30;

    private int score;
    private int timeRemaining;
    private Tile[][] board;
    private final List<Entity> entities = new ArrayList<>();
    private int itemsCollected = 0;
    private Boolean levelStatus;
    private final SoundPlayer SOUND = SoundPlayer.getInstance();

    public Level(final String filePath) throws FileNotFoundException {
        LevelLoader.loadLevel(filePath, this);
        this.itemsCollected = 0;
    }

    public Level() {}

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
            SOUND.playSound("door_open");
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
        triggerNeighboringBombs(validPos);
    }

    private void handleItemInteraction(final GroundMover entity,
                                       final Tile tile) {
        Item item = tile.getItem();

        if (entity instanceof Player) {
            handlePlayerCollection(item, tile);
        } else {
            handleThiefCollection(item, tile);
        }
    }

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
            SOUND.playSound("gate_open");
        }
    }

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

    private void triggerNeighboringBombs(final Coord pos) {
        int[][] neighbors = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};

        for (int[] offset : neighbors) {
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

    public int getScore() {
        return score;
    }

    public int getWidth() {
        return board[0].length;
    }

    public int getHeight() {
        return board.length;
    }

    public List<Entity> getEntities() {
        return entities;
    }

    public void addTime(final int seconds) {
        timeRemaining += seconds;
    }

    public int getTimeRemaining() {
        return timeRemaining;
    }

    public Boolean getLevelStatus() {
        return levelStatus;
    }

    public Tile[][] getBoard() {
        return board;
    }

    public void decrementTime() {
        if (timeRemaining > 0) {
            timeRemaining--;
        } else {
            levelStatus = false;
        }
        tickAllBombs();
    }

    public void setLevelStatus(final Boolean levelStatus) {
        this.levelStatus = levelStatus;
    }

    public Tile getTile(int x, int y) {
        return board[y][x];
    }

    public void setBoard(Tile[][] board) {
        this.board = board;
    }

    public void setTimeRemaining(int time) {
        this.timeRemaining = time;
    }

    public void addEntity(Entity entity) {
        this.entities.add(entity);
    }

    void setScore(int score) {
        this.score = score;
    }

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

    private void saveItem(PrintWriter out, Item item, int x, int y) {
        String type;

        if (item instanceof Jewel) {
            type = switch (item.getValue()) {
                case 5 -> "SilverCoin";
                case 10 -> "GoldCoin";
                case 25 -> "Ruby";
                case 50 -> "Diamond";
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
            out.println(type + " " + x + " " + y + " " + ((Gate) item).getGateType());
        } else if (item instanceof Door) {
            Door door = (Door) item;
            out.println(type + " " + x + " " + y + " " + door.getValue());
        } else if (item instanceof Bomb) {
            Bomb bomb = (Bomb) item;
            if (bomb.isArmed()) {
                out.println(type + " " + x + " " + y + " " + bomb.getCountdown());
            } else {
                out.println(type + " " + x + " " + y);
            }
        } else {
            out.println(type + " " + x + " " + y);
        }
    }

    public int getItemsCollected() {
        return itemsCollected;
    }

    public void setItemsCollected(int count) {
        this.itemsCollected = count;
    }
}
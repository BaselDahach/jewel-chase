package game.entities;

import game.engine.Coord;
import game.items.*;
import game.level.*;

import java.util.*;

/**
 * Smart Thief NPC that uses pathfinding to collect loot and reach the exit.
 * Prioritizes collecting loot/levers, then moves toward the door.
 *
 * @author Oliver James
 * @author Allen Joshy
 */
public class SmartThief extends GroundMover implements AI {

    /**
     * Constructor for SmartThief.
     *
     * @param x         X coordinate
     * @param y         Y coordinate
     * @param direction Initial direction
     */
    public SmartThief(int x, int y, Direction direction) {
        super(x, y, direction);
    }

    /**
     * Update AI logic - called every tick.
     * Moves toward nearest loot/lever, or toward door if all collected.
     *
     * @param level Current level
     */
    @Override
    public void updateAI(Level level) {
        Direction nextDirection = findNearestTarget(level);

        if (nextDirection != null) {
            setCurrentDirection(nextDirection);
            Coord currentPos = getPosition();
            Coord newPos = getPositionInDirection(currentPos, nextDirection);
            level.moveGroundMover(this, newPos);
        }
    }

    /**
     * Find the nearest target (prioritizes collectables, then doors).
     *
     * @param level Current level
     * @return Coordinate of nearest target, or null if none reachable
     */
    private Direction findNearestTarget(Level level) {
        Tile[][] board = level.getBoard();
        List<Coord> collectablePositions = new ArrayList<>();
        List<Coord> doorPositions = new ArrayList<>();

        // Scan board for collectables and doors
        for (int y = 0; y < board.length; y++) {
            for (int x = 0; x < board[y].length; x++) {
                Item item = board[y][x].getItem();
                if (item instanceof Collectable) {
                    collectablePositions.add(new Coord(x, y));
                } else if (item instanceof Door) {
                    doorPositions.add(new Coord(x, y));
                }
            }
        }
        // If any collectables were found, find nearest one
        if (!collectablePositions.isEmpty()) {
            return getFirstDirection(level, collectablePositions);
        } else if (!doorPositions.isEmpty()) {
            return getFirstDirection(level, doorPositions);
        } else {
            return getRandomValidDirection(level, position);
        }
    }

    /**
     * Use BFS to find direction toward nearest target.
     *
     * @param level   Current level
     * @param targets List of target positions
     * @return First direction to move, or null if unreachable
     */
    private Direction getFirstDirection(Level level, List<Coord> targets) {
        Queue<Coord> queue = new LinkedList<>();
        Coord[][] parent = new Coord[level.getHeight()][level.getWidth()];
        boolean[][] visited = new boolean[level.getHeight()][level.getWidth()];

        queue.add(position);
        visited[position.getY()][position.getX()] = true;
        parent[position.getY()][position.getX()] = null;

        while (!queue.isEmpty()) {
            Coord current = queue.poll();

            // Check if we found a target
            for (Coord target : targets) {
                if (current.getX() == target.getX()
                        && current.getY() == target.getY()) {
                    // Found target - reconstruct first direction
                    return getFirstMoveDirection(parent, position, target);
                }
            }

            // Explore neighbors (BFS PART!!!)
            for (Direction dir : Direction.values()) {
                Coord neighbor = getPositionInDirection(current, dir);

                Coord validNeighbor = level.getValidCoord(
                        current, neighbor, this);
                boolean isValidNeighbor = validNeighbor != null;

                if (isValidNeighbor && !visited[validNeighbor.getY()]
                        [validNeighbor.getX()]) {
                    // Check if it's a target or passable
                    boolean isTarget = false;
                    for (Coord target : targets) {
                        if (validNeighbor.getX() == target.getX()
                                && validNeighbor.getY() == target.getY()) {
                            isTarget = true;
                            break;
                        }
                    }
                    if (isTilePassable(level, validNeighbor) || isTarget) {
                        visited[validNeighbor.getY()][validNeighbor.getX()]
                                = true;
                        parent[validNeighbor.getY()][validNeighbor.getX()]
                                = current;
                        queue.add(validNeighbor);
                    }
                }
            }
        }
        return getRandomValidDirection(level, position);
    }

    /**
     * Get the move direction of the first tile in the path from BFS parent map.
     *
     * @param parent Parent 2D array from BFS
     * @param start  Start position
     * @param target Target position
     * @return First direction to move
     */
    private Direction getFirstMoveDirection(Coord[][] parent,
                                            Coord start,
                                            Coord target) {
        Coord current = target;
        Coord previous = parent[current.getY()][current.getX()];

        // Walk back until we find the step immediately after start
        while (previous != null) {
            Coord grandparent = parent[previous.getY()][previous.getX()];
            if (grandparent == null) {
                break; // previous is start
            }
            if (grandparent.getX() == start.getX()
                    && grandparent.getY() == start.getY()) {
                current = previous;
                break;
            }
            current = previous;
            previous = grandparent;
        }

        // Determine direction from start to first step
        int dx = current.getX() - start.getX();
        int dy = current.getY() - start.getY();

        if (dx > 0) {
            return Direction.RIGHT;
        }
        if (dx < 0) {
            return Direction.LEFT;
        }
        if (dy > 0) {
            return Direction.DOWN;
        }
        if (dy < 0) {
            return Direction.UP;
        }

        return null;
    }

    /**
     * Check if a tile is passable.
     *
     * @param level Current level
     * @param pos   Position to check
     * @return true if passable, false otherwise
     */
    private boolean isTilePassable(Level level, Coord pos) {
        Tile tile = level.getTile(pos.getX(), pos.getY());

        Entity occupant = tile.getOccupant();
        Item item = tile.getItem();

        // Blocked by anything
        return !(occupant instanceof GroundMover)
                && !(item instanceof Bomb) && !(item instanceof Gate);
    }

    /**
     * Get a random valid direction to move.
     *
     * @param level      Current level
     * @param currentPos Current position
     * @return Random valid direction, or null if none
     */
    private Direction getRandomValidDirection(Level level, Coord currentPos) {
        List<Direction> validDirections = new ArrayList<>();
        for (Direction dir : Direction.values()) {
            Coord neighbor = getPositionInDirection(currentPos, dir);
            boolean isValid = level.getValidCoord(currentPos,
                    neighbor, this) != null;

            if (isValid && isTilePassable(level, neighbor)) {
                validDirections.add(dir);
            }
        }

        if (validDirections.isEmpty()) {
            return null;
        } else {
            return validDirections.get(new Random()
                    .nextInt(validDirections.size()));
        }
    }

    /**
     * Get coordinate in a given direction.
     *
     * @param pos       Current position
     * @param direction Direction to move
     * @return New coordinate
     */
    private Coord getPositionInDirection(Coord pos, Direction direction) {
        return switch (direction) {
            case UP -> new Coord(pos.getX(), pos.getY() - 1);
            case DOWN -> new Coord(pos.getX(), pos.getY() + 1);
            case LEFT -> new Coord(pos.getX() - 1, pos.getY());
            case RIGHT -> new Coord(pos.getX() + 1, pos.getY());
        };
    }
}

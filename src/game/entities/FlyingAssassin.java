package game.entities;

import game.level.*;
import javafx.scene.image.Image;

/**
 * Class to represent the FlyingAssassin
 * @author Jacob Langley
 * @author Allen Joshy
 */
public class FlyingAssassin extends Entity implements AI {

    /**
     * Constructor for Flying Assassin.
     *
     * @param x Initial x position on the grid
     * @param y Initial y position on the grid
     * @param direction current direction flying assassin is facing.
     */
    public FlyingAssassin(int x, int y, Direction direction) {
        super(x, y, "/assets/flying-assassin/Flying_AssassinResizeUP.png", direction);
    }

    /**
     * Method implemented from AI interface, makes FlyingAssassin check/update its position based
     * on ticks in the Main class.
     *
     * @param level Current level the Game is running
     */
    @Override
    public void updateAI(Level level) {
        // Direction x and y, 0 = no movement
        int dx = 0;
        int dy = 0;

        // Add movement to directionX/Y
        switch (getCurrentDirection()) {
            case UP -> dy = -1;
            case DOWN -> dy = 1;
            case LEFT -> dx = -1;
            case RIGHT -> dx = 1;
        }

        // Apply movement to nextX/Y
        int nextX = getPosition().getX() + dx;
        int nextY = getPosition().getY() + dy;

        // Is nextPos outside of borders
        if (nextX < 0 || nextX >= level.getWidth()
                || nextY < 0 || nextY >= level.getHeight()) {
            // Reverse directions
            setCurrentDirection(Direction.values()[getCurrentDirection().ordinal() ^ 1]);
            dx = -dx;
            dy = -dy;
        }

        // Update image
        setImage(new Image("/assets/flying-assassin/Flying_AssassinResize" + getCurrentDirection() + ".png"));

        Tile[][] board = level.getBoard();
        // Now set positions + direction movement
        // adjusted so it also occupies a tile
        board[getPosition().getY()][getPosition().getX()].setOccupant(null);
        position.setX(position.getX() + dx);
        position.setY(position.getY() + dy);

        // Check kill
        if (board[getPosition().getY()][getPosition().getX()].getOccupant() != null) {
            level.getEntities().remove(board[getPosition().getY()][getPosition().getX()].getOccupant());
        }

        //update occupying tile
        board[getPosition().getY()][getPosition().getX()].setOccupant(this);
    }
}
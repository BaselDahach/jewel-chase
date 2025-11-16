/**
 * Class to represent the player on a level board
 */
public class Player extends GroundMover implements Movable{
    public Player(Tile position, Level currentLevel, Direction direction) {
        super(position, currentLevel, direction);
    }
}

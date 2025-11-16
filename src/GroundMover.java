import java.lang.invoke.DirectMethodHandle$Holder;

/**
 * Groups together all entities that follow the ground based movement rules, producing methods for
 * all to inherit
 */
public abstract class GroundMover implements Movable {
    // Testing if I can successfully push a change - James
    protected Tile position;
    protected Level currentLevel;
    protected Direction direction;

    public GroundMover(Tile position, Level currentLevel, Direction direction) {
        this.position = position;
        this.currentLevel = currentLevel;
        this.direction = direction;
    }
}

/**
 * Class to represent the Floor Following Thief
 */
public class FloorFollowingThief extends GroundMover {
    private Colour colour;

    public FloorFollowingThief(int x, int y, Colour colour) {
        super(x, y, "/assets/playerLeft.png");
        this.colour = colour;
    }

}

/**
 * Class to represent the SmartThief
 */
public class SmartThief extends GroundMover {

    public SmartThief(int x, int y, Direction direction) {
        super(x, y, "/assets/Smart_Thief.png");
        this.currentDirection = direction;
    }

}

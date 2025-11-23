package game.items;

import javafx.scene.image.Image;
import game.level.Coord;

public class Gate extends UnCollectable {

    private Gate(Image icon, Coord position, int gateType) {
        super(icon, position, gateType); // 0 = red, 1 = green
    }

    public static Gate createFromType(int gateType, Coord position) {
        String imagePath = gateType == 0 ?
                "/assets/lever-gate/Gate_Red.png" :
                "/assets/lever-gate/Gate_Green.png";

        return new Gate(new Image(imagePath), position, gateType);
    }

    @Override
    public boolean onInteraction() {
        return false; // Always blocks movement
    }

    public int getGateType() {
        return value; // 0 = red, 1 = green
    }
}
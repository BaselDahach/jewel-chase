import javafx.scene.image.Image;

/**
 * Bomb collectable that explodes when triggered
 */
public class Bomb extends Collectable {
    private boolean armed = false;
    private int countdown = 3;

    public Bomb(int x, int y) {
        super(x, y, "/assets/bomb/Bomb_Unarmed.png");
    }

    public void arm() {
        armed = true;
        updateBombImage();
    }

    public void tick() {
        if (armed && countdown > 0) {
            countdown--;
            updateBombImage();
        }
    }

    private void updateBombImage() {
        if (!armed) {
            setImage(new Image("/assets/bomb/Bomb_Unarmed.png"));
        } else {
            switch (countdown) {
                case 3: setImage(new Image("/assets/bomb/Bomb_Time3.png")); break;
                case 2: setImage(new Image("/assets/bomb/Bomb_Time2.png")); break;
                case 1: setImage(new Image("/assets/bomb/Bomb_Time1.png")); break;
                case 0: explode(); break;
            }
        }
    }

    @Override
    protected void onCollect() {
        // Bomb cannot be collected directly, needs to be triggered
        System.out.println("Bomb cannot be collected directly!");
    }

    private void explode() {
        System.out.println("Bomb exploded!");
        // Implement explosion logic
    }

    public boolean isArmed() { return armed; }
    public int getCountdown() { return countdown; }
}
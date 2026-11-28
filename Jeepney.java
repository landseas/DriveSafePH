import java.awt.Color;
import java.util.Random;

/** NPC jeepney that drives along and randomly stops to "load passengers". */
public class Jeepney extends Vehicle {
    private final double dx, dy;
    private int stopTimer = 0;
    private boolean wrap = true;                  // false in endless modes, where the world scrolls instead
    private final Random rng = new Random();

    /** Drives up the road slowly. */
    public Jeepney(double x, double y) {
        this(x, y, 0, -0.5);
    }

    /** dx/dy are pixels per frame. A horizontal jeepney is drawn wide, a vertical one tall. */
    public Jeepney(double x, double y, double dx, double dy) {
        super(x, y, dx != 0 ? 70 : 36, dx != 0 ? 36 : 70, 1.0, 0.02, 0.05);
        this.dx = dx;
        this.dy = dy;
        loadSprite("/images/jeepney.png");
    }

    @Override
    public void update() {
        if (stopTimer > 0) {                       // stopped: loading passengers
            stopTimer--;
            return;
        }
        if (rng.nextInt(350) == 0) {               // sudden stop
            stopTimer = 100;
            return;
        }
        x += dx;
        y += dy;
        if (!wrap) return;
        // wrap around the screen so traffic keeps coming
        if (y < -height) y = Scenario.HEIGHT;
        if (y > Scenario.HEIGHT) y = -height;
        if (x < -width) x = Scenario.WIDTH;
        if (x > Scenario.WIDTH) x = -width;
    }

    public void setWrap(boolean wrap) { this.wrap = wrap; }

    @Override
    protected Color getColor() { return new Color(240, 190, 40); }
}

import java.awt.Color;
import java.util.Random;

/** Walks back and forth across the road and sometimes stops in the middle of it. */
public class Pedestrian extends Entity {
    private static final int MIN_X = 215;
    private static final int MAX_X = 570;

    private double dx;
    private int pauseTimer = 0;
    private final Random rng = new Random();

    public Pedestrian(double x, double y, double speed) {
        super(x, y, 16, 16);
        this.dx = speed;
        loadSprite("/images/pedestrian.png");
    }

    @Override
    public void update() {
        if (pauseTimer > 0) {
            pauseTimer--;
            return;
        }
        x += dx;
        if (x < MIN_X || x > MAX_X) dx = -dx;
        if (rng.nextInt(400) == 0) pauseTimer = 70;   // jaywalker stops in the road
    }

    @Override
    protected Color getColor() { return new Color(255, 120, 40); }
}

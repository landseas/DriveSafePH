import java.awt.*;

/** Cycles green -> yellow -> red. Also draws the stop line across the road. */
public class TrafficLight extends Entity {
    private enum Phase { GREEN, YELLOW, RED }

    private static final int GREEN_FRAMES = 300;
    private static final int YELLOW_FRAMES = 90;
    private static final int RED_FRAMES = 240;

    private Phase phase = Phase.GREEN;
    private int timer = 0;
    private final int stopLineY;

    /** The light stands beside the road, just above the stop line. */
    public TrafficLight(int x, int stopLineY) {
        super(x, stopLineY - 70, 24, 60);
        this.stopLineY = stopLineY;
    }

    @Override
    public void update() {
        timer++;
        if (phase == Phase.GREEN && timer >= GREEN_FRAMES) change(Phase.YELLOW);
        else if (phase == Phase.YELLOW && timer >= YELLOW_FRAMES) change(Phase.RED);
        else if (phase == Phase.RED && timer >= RED_FRAMES) change(Phase.GREEN);
    }

    private void change(Phase next) { phase = next; timer = 0; }

    public boolean isRed() { return phase == Phase.RED; }
    public int getStopLineY() { return stopLineY; }

    @Override
    public void draw(Graphics g) {
        g.setColor(Color.WHITE);                                   // stop line
        g.fillRect(Scenario.ROAD_LEFT, stopLineY, Scenario.ROAD_RIGHT - Scenario.ROAD_LEFT, 4);

        g.setColor(Color.BLACK);                                   // light box
        g.fillRect((int) x, (int) y, width, height);
        g.setColor(phase == Phase.RED ? Color.RED : new Color(90, 0, 0));
        g.fillOval((int) x + 4, (int) y + 4, 16, 16);
        g.setColor(phase == Phase.YELLOW ? Color.YELLOW : new Color(90, 90, 0));
        g.fillOval((int) x + 4, (int) y + 22, 16, 16);
        g.setColor(phase == Phase.GREEN ? Color.GREEN : new Color(0, 90, 0));
        g.fillOval((int) x + 4, (int) y + 40, 16, 16);
    }

    @Override
    protected Color getColor() { return Color.BLACK; }
}

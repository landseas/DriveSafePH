import java.awt.Color;

/** The player's car. Steered with left/right and driven upward with the speed from Vehicle. */
public class Car extends Vehicle {
    private double prevY;
    private int steer;                    // -1 left, 0 straight, +1 right
    private int lastSteer = 0;            // last non-zero direction
    private int swerveCount = 0;          // left/right direction changes in a short time
    private int swerveTimer = 0;

    public Car(double x, double y) {
        super(x, y, 34, 60, 1.5, 0.02, 0.05);
        this.prevY = y;
        loadSprite("/images/car.png");
    }

    public void setSteer(int direction) { this.steer = direction; }

    @Override
    public void update() {
        prevY = y;
        setSpeed(getSpeed() - 0.005);                 // natural slowing when not accelerating
        y -= getSpeed();
        if (getSpeed() > 0.05) {
            x += steer * 2;                           // can only steer while moving
            trackSwerving();
        }
        x = Math.max(Scenario.ROAD_LEFT, Math.min(Scenario.ROAD_RIGHT - width, x));
    }

    /** Counts quick left-right-left-right changes so the detector can flag weaving. */
    private void trackSwerving() {
        if (swerveTimer > 0 && --swerveTimer == 0) swerveCount = 0;
        if (steer != 0) {
            if (lastSteer != 0 && steer != lastSteer) {
                swerveCount++;
                swerveTimer = 120;                    // changes must be within about 2 seconds of each other
            }
            lastSteer = steer;
        }
    }

    /** Used by the detector after a crash: stop and bounce back a little. */
    public void crash() {
        setSpeed(0);
        y += 15;
    }

    public boolean isStopped() { return getSpeed() < 0.05; }
    public int getSwerveCount() { return swerveCount; }
    public void resetSwerve() { swerveCount = 0; swerveTimer = 0; }
    public double getPrevY() { return prevY; }

    @Override
    protected Color getColor() { return new Color(30, 110, 230); }
}

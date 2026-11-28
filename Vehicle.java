/** A vehicle has a speed that is kept between 0 and its maximum (encapsulation). */
public abstract class Vehicle extends Entity {
    public static final double KMH_FACTOR = 40;   // pixels per frame -> km/h shown to the player

    private double speed;
    private double minSpeed = 0;
    private double maxSpeed;
    private final double acceleration;
    private final double brakePower;

    protected Vehicle(double x, double y, int w, int h, double maxSpeed, double acceleration, double brakePower) {
        super(x, y, w, h);
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.brakePower = brakePower;
    }

    public void accelerate() { setSpeed(speed + acceleration); }
    public void brake() { setSpeed(speed - brakePower); }

    public double getSpeed() { return speed; }
    public double getSpeedKmh() { return speed * KMH_FACTOR; }

    /** Setter that enforces the limits. */
    public void setSpeed(double s) { speed = Math.max(minSpeed, Math.min(maxSpeed, s)); }

    /** Endless modes raise these as the player goes farther, so the game keeps getting faster. */
    public void setSpeedRange(double min, double max) {
        minSpeed = min;
        maxSpeed = max;
        setSpeed(speed);
    }
}

import java.util.ArrayList;
import java.util.List;

/**
 * A level. FACTORY METHOD pattern: createTraffic() is the factory method.
 * Each subclass decides which entities appear in its own level.
 */
public abstract class Scenario {
    public static final int WIDTH = 800;
    public static final int HEIGHT = 600;
    public static final int ROAD_LEFT = 250;
    public static final int ROAD_RIGHT = 550;

    /** The factory method: every level creates its own pedestrians, vehicles, and lights. */
    protected abstract List<Entity> createTraffic();

    public abstract String getName();
    public abstract String getTip();

    /** Fixed roads punish weaving between lanes. Endless roads do not, because dodging traffic needs steering. */
    public boolean checksSwerving() { return true; }

    /** Top y of a horizontal cross street, or -1 if the level has none. */
    public int getCrossRoadY() { return -1; }

    /**
     * Endless and Limited modes ask the scenario for new traffic as the player drives.
     * Scenarios with a fixed road do not spawn anything.
     */
    public List<Entity> spawn(double y, double difficulty) {
        return new ArrayList<>();
    }

    /** GameManager calls this and never needs to know which entities were created. */
    public List<Entity> start() {
        return new ArrayList<>(createTraffic());
    }
}

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

/**
 * OBSERVER pattern: this is the subject. It checks the rules every frame and
 * notifies all subscribed observers. It knows nothing about scoring, display, or sound.
 */
public class ViolationDetector {
    private static final int COOLDOWN_FRAMES = 90;      // stops one event from firing 60 times
    private static final int BLOCK_FRAMES = 120;        // stopped in the intersection for ~2 seconds
    private static final int SWERVES_ALLOWED = 4;       // direction changes before it counts as weaving

    private final List<ViolationObserver> observers = new ArrayList<>();
    private int cooldown = 0;
    private int blockedFrames = 0;

    public void subscribe(ViolationObserver o) { observers.add(o); }

    private void report(Violation v) {
        for (ViolationObserver o : observers) o.onViolation(v);
        cooldown = COOLDOWN_FRAMES;
    }

    public void check(Car player, List<Entity> entities, Scenario scenario) {
        // blocking is counted every frame, even during the cooldown
        boolean blocking = isBlockingIntersection(player, scenario);
        blockedFrames = blocking ? blockedFrames + 1 : 0;

        if (cooldown > 0) {
            cooldown--;
            return;
        }

        for (Entity e : entities) {
            if (e instanceof Pedestrian && player.getBounds().intersects(e.getBounds())) {
                player.crash();
                report(new PedestrianViolation());
                return;
            }
            if (e instanceof Jeepney && player.getBounds().intersects(e.getBounds())) {
                player.crash();
                report(new CollisionViolation());
                return;
            }
            if (e instanceof TrafficLight) {
                TrafficLight light = (TrafficLight) e;
                boolean crossedLine = player.getPrevY() >= light.getStopLineY()
                                   && player.getY() < light.getStopLineY();
                if (light.isRed() && crossedLine) {
                    report(new RedLightViolation());
                    return;
                }
            }
        }

        if (blockedFrames >= BLOCK_FRAMES) {
            blockedFrames = 0;
            report(new BlockingIntersectionViolation());
            return;
        }

        if (scenario.checksSwerving() && player.getSwerveCount() >= SWERVES_ALLOWED) {
            player.resetSwerve();
            report(new SwervingViolation());
        }
    }

    /** True while the player sits (almost) still inside the cross street. */
    private boolean isBlockingIntersection(Car player, Scenario scenario) {
        int crossY = scenario.getCrossRoadY();
        if (crossY < 0 || !player.isStopped()) return false;
        Rectangle intersection = new Rectangle(Scenario.ROAD_LEFT, crossY, Scenario.ROAD_RIGHT - Scenario.ROAD_LEFT, 100);
        return player.getBounds().intersects(intersection);
    }
}

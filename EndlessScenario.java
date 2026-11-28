import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Used by the Endless and Limited modes. The road never ends, so instead of creating all the traffic
 * at the start, this scenario's factory method (spawn) keeps creating new traffic ahead of the player.
 */
public class EndlessScenario extends Scenario {
    private final Random rng = new Random();

    @Override
    protected List<Entity> createTraffic() {
        return new ArrayList<>();            // the road starts empty, traffic is spawned as you drive
    }

    @Override
    public List<Entity> spawn(double y, double difficulty) {
        List<Entity> traffic = new ArrayList<>();
        if (rng.nextInt(100) < 55) {
            double lane = rng.nextBoolean() ? 275 : 450;        // left or right lane
            Jeepney jeepney = new Jeepney(lane, y, 0, -0.5);
            jeepney.setWrap(false);
            traffic.add(jeepney);
        } else {
            double speed = 0.8 + rng.nextDouble() * 0.8 + difficulty * 0.1;
            boolean fromLeft = rng.nextBoolean();
            traffic.add(new Pedestrian(fromLeft ? 230 : 555, y, fromLeft ? speed : -speed));
        }
        return traffic;
    }

    @Override public boolean checksSwerving() { return false; }
    @Override public String getName() { return "Endless Road"; }
    @Override public String getTip() { return "Dodge the traffic and pedestrians. The road gets faster the farther you go."; }
}

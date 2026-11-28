import java.util.List;

/** Level 2: a traffic light with a stop line, and jeepneys crossing the intersection. */
public class IntersectionScenario extends Scenario {
    @Override
    protected List<Entity> createTraffic() {
        return List.of(
            new TrafficLight(560, 360),
            new Jeepney(0, 165, 1.2, 0),     // crosses left to right
            new Jeepney(700, 215, -1.0, 0),  // crosses right to left
            new Pedestrian(300, 420, 0.9)
        );
    }

    @Override public String getName() { return "Intersection"; }
    @Override public String getTip() { return "Stop on red, and never stop inside the intersection."; }
    @Override public int getCrossRoadY() { return 150; }
}

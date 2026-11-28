import java.util.List;

/** Level 1: children crossing the road. */
public class SchoolZoneScenario extends Scenario {
    @Override
    protected List<Entity> createTraffic() {
        return List.of(
            new Pedestrian(300, 380, 1.0),
            new Pedestrian(480, 260, 0.8),
            new Pedestrian(260, 170, 1.2),
            new Jeepney(275, 450)            // slow jeepney in the left lane
        );
    }

    @Override public String getName() { return "School Zone"; }
    @Override public String getTip() { return "Slow down and give way to pedestrians crossing the road."; }
}

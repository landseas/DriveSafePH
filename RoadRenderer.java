import java.awt.*;

/** Draws the road: grass, sidewalks, lanes, the cross street, and the finish line. */
public class RoadRenderer {

    public void draw(Graphics2D g, GameManager game) {
        int crossY = game.getScenario().getCrossRoadY();
        int crossH = 100;

        g.setColor(new Color(76, 140, 62));                         // grass
        g.fillRect(0, 0, Scenario.WIDTH, Scenario.HEIGHT);
        g.setColor(new Color(200, 190, 160));                       // sidewalks
        g.fillRect(Scenario.ROAD_LEFT - 40, 0, 40, Scenario.HEIGHT);
        g.fillRect(Scenario.ROAD_RIGHT, 0, 40, Scenario.HEIGHT);
        g.setColor(new Color(70, 70, 75));                          // main road
        g.fillRect(Scenario.ROAD_LEFT, 0, Scenario.ROAD_RIGHT - Scenario.ROAD_LEFT, Scenario.HEIGHT);
        if (crossY >= 0) {                                          // cross street
            g.fillRect(0, crossY, Scenario.WIDTH, crossH);
        }

        int off = game.getScrollOffset();                           // dashes move when the road scrolls
        g.setColor(Color.WHITE);                                    // lane dashes
        for (int y = -40 + off; y < Scenario.HEIGHT; y += 40) {
            boolean inCross = crossY >= 0 && y + 20 > crossY && y < crossY + crossH;
            if (!inCross) g.fillRect(398, y, 4, 20);
        }
        g.setColor(new Color(235, 200, 60));                        // curb marks, they also show the speed
        for (int y = -40 + off; y < Scenario.HEIGHT; y += 40) {
            g.fillRect(Scenario.ROAD_LEFT - 6, y, 6, 20);
            g.fillRect(Scenario.ROAD_RIGHT, y, 6, 20);
        }

        if (game.getMode() != GameManager.Mode.SCENARIO) return;    // no finish line on an endless road
        drawFinishLine(g);
    }

    private void drawFinishLine(Graphics2D g) {
        for (int x = Scenario.ROAD_LEFT; x < Scenario.ROAD_RIGHT; x += 20) {
            g.setColor(((x / 20) % 2 == 0) ? Color.WHITE : Color.BLACK);
            g.fillRect(x, GameManager.FINISH_Y, 20, 10);
        }
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("FINISH", Scenario.ROAD_RIGHT + 50, GameManager.FINISH_Y + 10);
    }
}

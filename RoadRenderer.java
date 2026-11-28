import java.awt.*; // provides classes for drawing shapes, colors, and text

/** 
* Draws the road elements, including grass, sidewalks, and lanes, cross street, and finish line.
*/
public class RoadRenderer {

    // draws the road and its elements using the game information
    public void draw(Graphics2D g, GameManager game) {
        int crossY = game.getScenario().getCrossRoadY(); // gets vertical position of the cross street
        int crossH = 100; // sets height of the cross street

        // draws the grass background
        g.setColor(new Color(76, 140, 62));                       
        g.fillRect(0, 0, Scenario.WIDTH, Scenario.HEIGHT);

        // draws the sidewalks on both sides of the road
        g.setColor(new Color(200, 190, 160));                       
        g.fillRect(Scenario.ROAD_LEFT - 40, 0, 40, Scenario.HEIGHT);
        g.fillRect(Scenario.ROAD_RIGHT, 0, 40, Scenario.HEIGHT);

        // draws the main road
        g.setColor(new Color(70, 70, 75));                         
        g.fillRect(Scenario.ROAD_LEFT, 0, Scenario.ROAD_RIGHT - Scenario.ROAD_LEFT, Scenario.HEIGHT);
        
        // draws the cross street if it exists
        if (crossY >= 0) {                                          // cross street
            g.fillRect(0, crossY, Scenario.WIDTH, crossH);
        }

        // gets the road's scrolling offset
        int off = game.getScrollOffset();

        // draws the white lane markings
        g.setColor(Color.WHITE);     

        // repeats the line markings down the road
        for (int y = -40 + off; y < Scenario.HEIGHT; y += 40) {
            // checks if a lane marking overlaps the cross street
            boolean inCross = crossY >= 0 && y + 20 > crossY && y < crossY + crossH;
            // draws the marking only if it is outside the cross street
            if (!inCross) g.fillRect(398, y, 4, 20);
        }

        // sets the color for the yellow curb markings, they also show the speed
        g.setColor(new Color(235, 200, 60));                       
        for (int y = -40 + off; y < Scenario.HEIGHT; y += 40) {
            // draw curb markings on both sides of the road
            g.fillRect(Scenario.ROAD_LEFT - 6, y, 6, 20);
            g.fillRect(Scenario.ROAD_RIGHT, y, 6, 20);
        }

        // skips the finish line if the game is not in Scenario mode
        if (game.getMode() != GameManager.Mode.SCENARIO) return;    // no finish line on an endless road
        drawFinishLine(g); // draws finish line in Scneario mode
    }

    // draws the checkered finish line and its label
    private void drawFinishLine(Graphics2D g) {
        // creates alternating white and black squares 
        for (int x = Scenario.ROAD_LEFT; x < Scenario.ROAD_RIGHT; x += 20) {
            g.setColor(((x / 20) % 2 == 0) ? Color.WHITE : Color.BLACK);
            g.fillRect(x, GameManager.FINISH_Y, 20, 10);
        }
        // sets font and color for the FINISH label
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        // displays the FINISH label beside finish line
        g.drawString("FINISH", Scenario.ROAD_RIGHT + 50, GameManager.FINISH_Y + 10);
    }
}

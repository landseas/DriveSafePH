import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;

/** Draws the game, runs the ~60 FPS loop with a Swing Timer, and reads the keyboard. */
public class GamePanel extends JPanel implements ActionListener, KeyListener {
    private final GameManager game = new GameManager();
    private final Timer timer = new Timer(16, this);
    private boolean up, down, left, right;

    public GamePanel() {
        setPreferredSize(new Dimension(Scenario.WIDTH, Scenario.HEIGHT));
        setFocusable(true);
        addKeyListener(this);
        timer.start();
    }

    // ---------- game loop ----------
    @Override
    public void actionPerformed(ActionEvent e) {
        if (game.getState() == GameManager.State.PLAYING) {
            Car player = game.getPlayer();
            if (up) player.accelerate();
            if (down) player.brake();
            player.setSteer((right ? 1 : 0) - (left ? 1 : 0));
        }
        game.update();
        repaint();
    }

    // ---------- drawing ----------
    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawRoad(g);
        for (Entity en : game.getEntities()) en.draw(g);   // polymorphism
        game.getPlayer().draw(g);
        game.getHud().draw(g, game);
    }

    private void drawRoad(Graphics2D g) {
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

        // finish line (checkered)
        for (int x = Scenario.ROAD_LEFT; x < Scenario.ROAD_RIGHT; x += 20) {
            g.setColor(((x / 20) % 2 == 0) ? Color.WHITE : Color.BLACK);
            g.fillRect(x, GameManager.FINISH_Y, 20, 10);
        }
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("FINISH", Scenario.ROAD_RIGHT + 50, GameManager.FINISH_Y + 10);
    }

    // ---------- keyboard ----------
    @Override public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                if (!up) game.moveMenu(-1);          // ignore key auto-repeat in the menu
                up = true;
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                if (!down) game.moveMenu(1);
                down = true;
                break;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:     left = true; break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:     right = true; break;
            case KeyEvent.VK_ENTER: game.nextAction(); break;     // select, continue, or retry
            case KeyEvent.VK_P:     game.togglePause(); break;
            case KeyEvent.VK_ESCAPE: game.escape(); break;        // pause, or back from instructions
            case KeyEvent.VK_R:     game.restartLevel(); break;
            case KeyEvent.VK_Q:     game.quitToMenu(); break;
            case KeyEvent.VK_M:     game.getSound().toggleMute(); break;
        }
    }
    @Override public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:     up = false; break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:     down = false; break;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:     left = false; break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:     right = false; break;
        }
    }
    @Override public void keyTyped(KeyEvent e) { }
}

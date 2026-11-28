import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Runs the ~60 FPS loop with a Swing Timer and paints each frame. Keys and road drawing live in other classes. */
public class GamePanel extends JPanel implements ActionListener {
    private final GameManager game = new GameManager();
    private final InputHandler input = new InputHandler(game);     // reads the keyboard
    private final RoadRenderer road = new RoadRenderer();          // draws the road
    private final Timer timer = new Timer(16, this);

    public GamePanel() {
        setPreferredSize(new Dimension(Scenario.WIDTH, Scenario.HEIGHT));
        setFocusable(true);
        addKeyListener(input);
        timer.start();
    }

    // ---------- game loop ----------
    @Override
    public void actionPerformed(ActionEvent e) {
        if (game.getState() == GameManager.State.PLAYING) {
            Car player = game.getPlayer();
            if (input.isUp()) player.accelerate();
            if (input.isDown()) player.brake();
            player.setSteer((input.isRight() ? 1 : 0) - (input.isLeft() ? 1 : 0));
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

        road.draw(g, game);
        for (Entity en : game.getEntities()) en.draw(g);   // polymorphism
        game.getPlayer().draw(g);
        game.getHud().draw(g, game);
    }
}

import javax.swing.JPanel; // provides JPanel for displaying game
import javax.swing.Timer; // provides Timer for 16 ms game loop
import java.awt.*; // provides graphics, colors, and dimensions for drawing
import java.awt.event.ActionEvent; // represents events triggered by Timer
import java.awt.event.ActionListener; // handles timer events through actionPerformed()

/** GamePanel is responsible for coordinating game interface.
* 1. Runs the game loop using Swing timer.
* 2. Processes player movememt based on keyboard input.
* 3. Draws game elements on the screen.
**/
public class GamePanel extends JPanel implements ActionListener {
    private final GameManager game = new GameManager(); // creates GameManager object
    private final InputHandler input = new InputHandler(game); // creates InputHandler object and passes GameManager to it
    private final RoadRenderer road = new RoadRenderer(); // creates RoadRenderer object to draw road, grass, sidewalks, lane markings, finish line
    private final Timer timer = new Timer(16, this); // create Swing Timer that triggers an event every 16 ms

    public GamePanel() {
        setPreferredSize(new Dimension(Scenario.WIDTH, Scenario.HEIGHT)); //sets preferred dimensions of game panel.
        setFocusable(true); // allows panel to receive keyboard focus
        addKeyListener(input); // InputHandler will now receive keyboard events from this panel
        timer.start(); // starts timer
    }

    // ---- GAME LOOP ----
    /** 
    * Called automatically whenever the Timer generates an event
    * Processes player movement, updates game, and requests the screen to be redrawn
    */
    @Override
    public void actionPerformed(ActionEvent e) {
        // checks whther the current game state is playing
        // player movement is only ptocesses while game is active
        if (game.getState() == GameManager.State.PLAYING) {
            Car player = game.getPlayer(); // gets player's Car object from GameManager
            if (input.isUp()) player.accelerate(); // accelerate if UP or W key is being held
            if (input.isDown()) player.brake(); // breaks if DOWN or S is being held
            // determine player's steering direction
            // right key = -1, left key = , neither = 0, both keys = 0
            player.setSteer((input.isRight() ? 1 : 0) - (input.isLeft() ? 1 : 0)); 
        }
        game.update(); // updates game logic, actual operations are handled by GameManager
        repaint();
    }

    // ---- DRAWING ----
    /**
    * Responsible for drawing game elements on screen
    * Swing automatically calls this method when panel needs repainting
    */
    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0); // clears previous frame before drawing updated one
        Graphics2D g = (Graphics2D) g0; // converts Graphics into Graphics2D, to provide additional drawing features
        // enables anti-aliasing to make shapes and lines look smoother
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        road.draw(g, game); // delegates road drawing to the RoadRender class
        // draws all entities currently managed by the game
        // each entity can have its own implementation of draw()
        for (Entity en : game.getEntities()) en.draw(g);   // polymorphism
        game.getPlayer().draw(g); // draw player's car
        // draws HUD: displays information about the current game
        // the GameManager is passed so the HUD can access game information
        game.getHud().draw(g, game);
    }
}

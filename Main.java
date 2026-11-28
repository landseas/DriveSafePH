import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** Entry point. Creates the window and starts the game. Swing windows belong on the Event Dispatch Thread. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("DriveSafe PH");
            GamePanel panel = new GamePanel();
            frame.add(panel);
            frame.pack();                                   // size comes from the panel
            frame.setResizable(false);
            frame.setLocationRelativeTo(null);              // center on screen
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);
            panel.requestFocusInWindow();                   // needed so key presses are received
        });
    }
}

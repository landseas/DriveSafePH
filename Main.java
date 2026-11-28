import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** 
* Main class - the entry point of the game. 
* Creates the window and starts the game.
*/
public class Main {
    public static void main(String[] args) {
        // Runs GUI creation code on the EDT
        // Swing uses this special thread to safely create and update GUI components
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("DriveSafe PH"); // title displayed at top of window
            GamePanel panel = new GamePanel(); // creates instance of GamePanel where the actual game interface and graphics are displayed
            frame.add(panel); // adds GamePanel inside JFrame to allow game interface to appear inside the window
            frame.pack(); // size comes from the panel
            frame.setResizable(false); // prevents player from manually resizing game window 
            frame.setLocationRelativeTo(null); // position window at center of screen
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // ensure app terminates when player close window
            frame.setVisible(true); // make game window visible on screen
            panel.requestFocusInWindow(); // needed so key presses are received
        });
    }
}

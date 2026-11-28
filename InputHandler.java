import java.awt.event.KeyAdapter; // provides KeyAdapter for handling keyboard input
import java.awt.event.KeyEvent; // provides KeyEvent for detecting which key was pressed or released

/**
* Handles keyboard input and tracks which driving keys are being held.
* The game loop checks these key states to control the player's car.
*/
public class InputHandler extends KeyAdapter {
    private final GameManager game; // provides access to game actions and controls
    private boolean up, down, left, right; // tracks whether each movement key is currently being held

    public InputHandler(GameManager game) { // receives and stores the GameManager reference
        this.game = game;
    }

    // returns current state of each movement key
    public boolean isUp() { return up; }
    public boolean isDown() { return down; }
    public boolean isLeft() { return left; }
    public boolean isRight() { return right; }

    // handles actions whenever a keyboard key is pressed
    @Override
    public void keyPressed(KeyEvent e) {
        // checks which key was pressed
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
            case KeyEvent.VK_A:      left = true; break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:      right = true; break;
            case KeyEvent.VK_ENTER:  game.nextAction(); break;     // select, continue, or retry
            case KeyEvent.VK_P:      game.togglePause(); break;
            case KeyEvent.VK_ESCAPE: game.escape(); break;         // pause, or back from instructions
            case KeyEvent.VK_R:      game.restartLevel(); break;
            case KeyEvent.VK_Q:      game.quitToMenu(); break;
            case KeyEvent.VK_M:      game.getSound().toggleMute(); break;
            default: break;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:      up = false; break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:      down = false; break;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:      left = false; break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:      right = false; break;
            default: break;
        }
    }
}

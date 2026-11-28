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
                if (!up) game.moveMenu(-1); // moves menu selection up once
                up = true; // marks up key as held
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                if (!down) game.moveMenu(1); // moves menu selection down once
                down = true; // marks down key as held
                break;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:      left = true; break; // enables left steering
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:      right = true; break; // enables right steering
            case KeyEvent.VK_ENTER:  game.nextAction(); break; // selects, continues, or retries
            case KeyEvent.VK_P:      game.togglePause(); break; // pauses or resumes the game
            case KeyEvent.VK_ESCAPE: game.escape(); break; // pause, or return from instructions
            case KeyEvent.VK_R:      game.restartLevel(); break; // restart current level
            case KeyEvent.VK_Q:      game.quitToMenu(); break; // returns to main menu
            case KeyEvent.VK_M:      game.getSound().toggleMute(); break; // toggles game sound
            default: break; // does nothing if the key has no assigned action
        }
    }

    // handles movement keys when they are released
    @Override
    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:      up = false; break; // stops upward input
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:      down = false; break; // stops downward input
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:      left = false; break; // stops left steering
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:      right = false; break; // stops right steering
            default: break; // ignores keys that do not control movement
        }
    }
}

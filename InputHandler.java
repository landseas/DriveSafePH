import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/** Reads the keyboard. Remembers which driving keys are held so the game loop can ask each frame. */
public class InputHandler extends KeyAdapter {
    private final GameManager game;
    private boolean up, down, left, right;

    public InputHandler(GameManager game) {
        this.game = game;
    }

    public boolean isUp() { return up; }
    public boolean isDown() { return down; }
    public boolean isLeft() { return left; }
    public boolean isRight() { return right; }

    @Override
    public void keyPressed(KeyEvent e) {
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

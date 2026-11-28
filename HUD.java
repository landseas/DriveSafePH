import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Draws the menu, lives, mode information, violation messages, and the end screens. It is also an observer. */
public class HUD implements ViolationObserver {
    private String message = "";
    private int messageTimer = 0;               // frames left to show the message

    @Override
    public void onViolation(Violation v) {
        message = v.getMessage();
        messageTimer = 240;                     // about 4 seconds
    }

    public void tick() { if (messageTimer > 0) messageTimer--; }
    public void clearMessage() { message = ""; messageTimer = 0; }

    public void draw(Graphics2D g, GameManager game) {
        switch (game.getState()) {
            case MENU:         drawMenu(g, game); return;
            case INSTRUCTIONS: drawInstructions(g); return;
            default: break;
        }

        GameManager.Mode mode = game.getMode();
        ScoreManager score = game.getScore();
        String unit = (mode == GameManager.Mode.SCENARIO) ? " pts" : " m";

        // top bar
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRect(0, 0, Scenario.WIDTH, 52);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.drawString(modeTitle(game), 12, 20);
        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g.drawString(modeTip(game), 12, 42);

        // left panel: speed, lives, and mode information
        List<String> lines = new ArrayList<>();
        if (mode == GameManager.Mode.LIMITED) lines.add("Time: " + game.getRemainingSeconds() + " s");
        if (mode != GameManager.Mode.SCENARIO) lines.add("Distance: " + game.getDistanceMeters() + " m");
        lines.add("Best: " + score.getHighScore(game.getModeKey()) + unit);

        g.setColor(new Color(0, 0, 0, 170));
        g.fillRoundRect(10, 62, 200, 66 + 22 * lines.size(), 12, 12);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        g.drawString("Speed: " + (int) Math.round(game.getPlayer().getSpeedKmh()) + " km/h", 20, 88);
        for (int i = 0; i < ScoreManager.MAX_LIVES; i++) {
            drawHeart(g, 20 + i * 26, 98, i < score.getLives());
        }
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.PLAIN, 15));
        for (int i = 0; i < lines.size(); i++) {
            g.drawString(lines.get(i), 20, 140 + 22 * i);
        }

        // controls reminder
        g.setColor(new Color(255, 255, 255, 220));
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.drawString("Arrows / WASD: drive   P or Esc: pause   R: restart   M: mute"
                + (game.getSound().isMuted() ? " (muted)" : ""), 10, Scenario.HEIGHT - 8);

        // violation message
        if (messageTimer > 0) {
            g.setColor(new Color(150, 0, 0, 220));
            g.fillRoundRect(40, Scenario.HEIGHT - 80, Scenario.WIDTH - 80, 40, 12, 12);
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 15));
            g.drawString(message, 55, Scenario.HEIGHT - 55);
        }

        // pause and result screens
        String best = "Best: " + score.getHighScore(game.getModeKey()) + unit + (game.isNewBest() ? "   NEW BEST!" : "");
        switch (game.getState()) {
            case PAUSED:
                overlay(g, "Paused", "Press P or Esc to resume", "R: restart   Q: main menu");
                break;
            case WON:
                overlay(g, "Scenario complete!",
                        "Lives left: " + score.getLives() + "   Time: " + game.getElapsedSeconds() + " s",
                        "Score: " + score.getScore() + " pts   (" + score.getRating() + ")",
                        best,
                        "ENTER: play again   Q: main menu");
                break;
            case GAME_OVER:
                if (mode == GameManager.Mode.SCENARIO) {
                    overlay(g, "Out of lives",
                            "Remember: follow the rules to stay safe.",
                            "ENTER: try again   Q: main menu");
                } else {
                    overlay(g, "Game over",
                            "You drove " + game.getDistanceMeters() + " m",
                            best,
                            "ENTER: play again   Q: main menu");
                }
                break;
            case TIME_UP:
                overlay(g, "Time's up!",
                        "You drove " + game.getDistanceMeters() + " m",
                        best,
                        "ENTER: play again   Q: main menu");
                break;
            default:
                break;
        }
    }

    private String modeTitle(GameManager game) {
        switch (game.getMode()) {
            case ENDLESS: return "Endless Mode";
            case LIMITED: return "Limited Mode";
            default:      return "Scenario: " + game.getScenario().getName();
        }
    }

    private String modeTip(GameManager game) {
        switch (game.getMode()) {
            case ENDLESS: return game.getScenario().getTip();
            case LIMITED: return "Drive as far as you can before the 60 seconds run out.";
            default:      return game.getScenario().getTip();
        }
    }

    private void drawHeart(Graphics2D g, int x, int y, boolean full) {
        g.setColor(full ? new Color(230, 50, 70) : new Color(95, 95, 95));
        g.fillOval(x, y, 11, 11);
        g.fillOval(x + 9, y, 11, 11);
        g.fillPolygon(new int[] { x + 1, x + 19, x + 10 }, new int[] { y + 7, y + 7, y + 20 }, 3);
    }

    // ---------- main menu and instructions ----------
    private void drawMenu(Graphics2D g, GameManager game) {
        g.setColor(new Color(0, 0, 0, 215));
        g.fillRect(0, 0, Scenario.WIDTH, Scenario.HEIGHT);
        g.setColor(Color.WHITE);
        center(g, "DriveSafe PH", new Font("SansSerif", Font.BOLD, 52), 110);
        center(g, "A Filipino driving game about road safety", new Font("SansSerif", Font.PLAIN, 18), 145);

        for (int i = 0; i < GameManager.MENU_OPTIONS.length; i++) {
            boolean selected = (i == game.getMenuIndex());
            g.setColor(selected ? new Color(255, 205, 60) : Color.WHITE);
            String text = (selected ? "> " : "") + GameManager.MENU_OPTIONS[i] + (selected ? " <" : "");
            center(g, text, new Font("SansSerif", Font.BOLD, 24), 220 + i * 46);
        }

        int best = game.getMenuBest();
        if (best >= 0) {
            boolean scenario = game.getMenuIndex() < 2;
            g.setColor(new Color(255, 255, 255, 220));
            center(g, "Best score: " + best + (scenario ? " pts" : " m"), new Font("SansSerif", Font.PLAIN, 16), 510);
        }
        g.setColor(new Color(255, 255, 255, 200));
        center(g, "Up/Down or W/S to choose, ENTER to select", new Font("SansSerif", Font.PLAIN, 14), 545);
    }

    private void drawInstructions(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 225));
        g.fillRect(0, 0, Scenario.WIDTH, Scenario.HEIGHT);
        g.setColor(Color.WHITE);
        center(g, "How to play", new Font("SansSerif", Font.BOLD, 34), 70);

        String[] lines = {
            "Arrow keys or WASD: accelerate, brake, and steer.   P or Esc: pause.   M: mute.",
            "",
            "You have 3 lives. Every rule you break costs a life and plays a sound:",
            "  - Running a red light            - Hitting a jeepney or another vehicle",
            "  - Hitting a pedestrian           - Stopping inside the intersection",
            "  - Swerving left and right between lanes (scenario modes only)",
            "",
            "Scenario modes: drive to the finish line. More lives left and a faster time score higher.",
            "Endless mode: the road never ends and gets faster. Your score is the distance.",
            "Limited mode: like Endless, but you only have 60 seconds.",
            "",
            "Your best score in each mode is saved."
        };
        g.setFont(new Font("SansSerif", Font.PLAIN, 16));
        int y = 125;
        for (String line : lines) {
            g.drawString(line, 60, y);
            y += 29;
        }
        g.setColor(new Color(255, 205, 60));
        center(g, "Press ENTER or Esc to go back", new Font("SansSerif", Font.BOLD, 16), 560);
    }

    // ---------- helpers ----------
    private void overlay(Graphics2D g, String title, String... lines) {
        g.setColor(new Color(0, 0, 0, 190));
        g.fillRect(0, 0, Scenario.WIDTH, Scenario.HEIGHT);
        g.setColor(Color.WHITE);
        center(g, title, new Font("SansSerif", Font.BOLD, 34), 230);
        int y = 280;
        for (String line : lines) {
            center(g, line, new Font("SansSerif", Font.PLAIN, 19), y);
            y += 36;
        }
    }

    private void center(Graphics2D g, String text, Font font, int y) {
        g.setFont(font);
        int w = g.getFontMetrics().stringWidth(text);
        g.drawString(text, (Scenario.WIDTH - w) / 2, y);
    }
}

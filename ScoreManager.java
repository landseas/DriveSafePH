import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/** Observer that takes away a life for each violation, and remembers the highest score of every mode. */
public class ScoreManager implements ViolationObserver {
    public static final int MAX_LIVES = 3;

    private int lives = MAX_LIVES;
    private int score = 0;
    private final Properties highScores = new Properties();
    private final Path highScoreFile;

    public ScoreManager() {
        String custom = System.getProperty("drivesafe.highscore.file");   // lets tests use another file
        String path = (custom != null) ? custom
                : System.getProperty("user.home") + File.separator + ".drivesafeph_scores.properties";
        highScoreFile = Paths.get(path);
        loadHighScores();
    }

    @Override
    public void onViolation(Violation v) {
        lives = Math.max(0, lives - 1);
    }

    public int getLives() { return lives; }
    public boolean isOutOfLives() { return lives <= 0; }

    public void reset() {
        lives = MAX_LIVES;
        score = 0;
    }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    /** Safety rating of a finished scenario, based on how many lives are left. */
    public String getRating() {
        switch (lives) {
            case 3:  return "Excellent";
            case 2:  return "Good";
            case 1:  return "Fair";
            default: return "Unsafe";
        }
    }

    // ---------- highest score of each mode (saved in a small file so it survives restarts) ----------
    public int getHighScore(String modeKey) {
        try {
            return Integer.parseInt(highScores.getProperty(modeKey, "0"));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Saves the score if it beats the best of that mode. Returns true when it is a new best. */
    public boolean submitHighScore(String modeKey, int newScore) {
        if (newScore <= getHighScore(modeKey)) return false;
        highScores.setProperty(modeKey, String.valueOf(newScore));
        saveHighScores();
        return true;
    }

    private void loadHighScores() {
        try (InputStream in = Files.newInputStream(highScoreFile)) {
            highScores.load(in);
        } catch (IOException e) {
            // no saved scores yet
        }
    }

    private void saveHighScores() {
        try (OutputStream out = Files.newOutputStream(highScoreFile)) {
            highScores.store(out, "DriveSafe PH highest scores");
        } catch (IOException e) {
            // could not save: the scores still work until the game is closed
        }
    }
}

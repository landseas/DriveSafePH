import java.util.ArrayList;
import java.util.List;

/**
 * Game modes and game state. Also wires the observers to the detector.
 * Modes: Scenario (School Zone or Intersection, reach the finish line), Endless (the road never ends and
 * keeps getting faster), and Limited (Endless with a 60 second countdown).
 */
public class GameManager {
    public enum State { MENU, INSTRUCTIONS, PLAYING, PAUSED, WON, GAME_OVER, TIME_UP }
    public enum Mode { SCENARIO, ENDLESS, LIMITED }

    public static final int FINISH_Y = 60;
    public static final int FRAME_MS = 16;                       // one Timer tick
    public static final int LIMITED_MS = 60_000;
    private static final int PLAYER_Y_SCROLLING = 430;           // the car stays here while the road scrolls
    private static final double MAX_CRUISE = 5.0;               // top road speed (px per frame), reached at about 2,050 m

    public static final String[] MENU_OPTIONS = {
        "Scenario: School Zone", "Scenario: Intersection", "Endless Mode", "Limited Mode (60 seconds)",
        "Instructions", "Exit"
    };
    private static final String[] MODE_KEYS = { "school", "intersection", "endless", "limited" };

    private State state = State.MENU;
    private int menuIndex = 0;

    private Mode mode = Mode.SCENARIO;
    private String modeKey = "school";
    private Scenario scenario = new SchoolZoneScenario();

    private final ScoreManager score = new ScoreManager();
    private final HUD hud = new HUD();
    private final SoundManager sound = new SoundManager();
    private final ViolationDetector detector = new ViolationDetector();

    private List<Entity> entities = new ArrayList<>();
    private Car player;

    private double distance = 0;                  // pixels driven (scrolling modes)
    private double nextSpawnAt = 0;
    private int elapsedMs = 0;
    private int remainingMs = LIMITED_MS;
    private boolean newBest = false;

    public GameManager() {
        // Observer pattern: everyone who reacts to violations subscribes here
        detector.subscribe(score);
        detector.subscribe(hud);
        detector.subscribe(sound);

        showMenuBackground();
    }

    // ---------- starting modes ----------
    private void setMode(Mode mode, Scenario scenario, String key) {
        this.mode = mode;
        this.scenario = scenario;
        this.modeKey = key;
    }

    private void loadMode() {
        entities = scenario.start();                      // Factory Method: the scenario builds its own traffic
        player = new Car(450, isScrolling() ? PLAYER_Y_SCROLLING : 520);
        score.reset();
        hud.clearMessage();
        distance = 0;
        nextSpawnAt = 0;
        elapsedMs = 0;
        remainingMs = LIMITED_MS;
        newBest = false;
        state = State.PLAYING;
    }

    private void showMenuBackground() {
        setMode(Mode.SCENARIO, new SchoolZoneScenario(), "school");
        loadMode();
        state = State.MENU;
    }

    private boolean isScrolling() { return mode != Mode.SCENARIO; }

    // ---------- the game loop step ----------
    /** Called once per frame by the GamePanel. */
    public void update() {
        hud.tick();
        if (state != State.PLAYING) return;     // menu, pause, and end screens freeze the game

        elapsedMs += FRAME_MS;
        if (isScrolling()) updateDifficulty();

        for (Entity e : entities) e.update();   // polymorphism
        player.update();
        if (isScrolling()) scrollWorld();
        detector.check(player, entities, scenario);

        if (score.isOutOfLives()) {
            state = State.GAME_OVER;
            if (isScrolling()) finishRun();
        } else if (mode == Mode.SCENARIO && player.getY() <= FINISH_Y) {
            int timeBonus = Math.max(0, 60 - elapsedMs / 1000);
            score.setScore(score.getLives() * 100 + timeBonus);
            newBest = score.submitHighScore(modeKey, score.getScore());
            state = State.WON;
        } else if (mode == Mode.LIMITED) {
            remainingMs -= FRAME_MS;
            if (remainingMs <= 0) {
                remainingMs = 0;
                state = State.TIME_UP;
                finishRun();
            }
        }
    }

    /** The longer you drive, the faster the road: the car's minimum and maximum speed keep rising. */
    private void updateDifficulty() {
        double cruise = getCruiseSpeed();
        player.setSpeedRange(cruise, cruise + 1.0);
    }

    private double getCruiseSpeed() {
        return Math.min(MAX_CRUISE, 0.9 + distance / 5000.0);
    }

    /** The car stays in place and everything else moves down, so the road looks endless. */
    private void scrollWorld() {
        double dy = PLAYER_Y_SCROLLING - player.getY();
        player.setY(PLAYER_Y_SCROLLING);
        if (dy > 0) distance += dy;
        for (Entity e : entities) e.setY(e.getY() + dy);
        entities.removeIf(e -> e.getY() > Scenario.HEIGHT + 150 || e.getY() < -400);

        if (distance >= nextSpawnAt) {
            double cruise = getCruiseSpeed();
            entities.addAll(scenario.spawn(-90, cruise));          // Factory Method: new traffic ahead
            nextSpawnAt = distance + Math.max(170, 340 - 60 * (cruise - 0.9)) + Math.random() * 60;
        }
    }

    private void finishRun() {
        score.setScore(getDistanceMeters());
        newBest = score.submitHighScore(modeKey, score.getScore());
    }

    // ---------- menu ----------
    public void moveMenu(int delta) {
        if (state != State.MENU) return;
        int n = MENU_OPTIONS.length;
        menuIndex = (menuIndex + delta + n) % n;
    }

    private void selectMenu() {
        switch (menuIndex) {
            case 0: setMode(Mode.SCENARIO, new SchoolZoneScenario(), MODE_KEYS[0]); loadMode(); break;
            case 1: setMode(Mode.SCENARIO, new IntersectionScenario(), MODE_KEYS[1]); loadMode(); break;
            case 2: setMode(Mode.ENDLESS, new EndlessScenario(), MODE_KEYS[2]); loadMode(); break;
            case 3: setMode(Mode.LIMITED, new EndlessScenario(), MODE_KEYS[3]); loadMode(); break;
            case 4: state = State.INSTRUCTIONS; break;
            case 5: System.exit(0); break;
            default: break;
        }
    }

    private void toMenu() {
        menuIndex = 0;
        showMenuBackground();
    }

    /** Q key: back to the main menu from the pause or result screens. */
    public void quitToMenu() {
        if (state == State.PAUSED || state == State.WON
                || state == State.GAME_OVER || state == State.TIME_UP) toMenu();
    }

    // ---------- pause and other keys ----------
    public void togglePause() {
        if (state == State.PLAYING) state = State.PAUSED;
        else if (state == State.PAUSED) state = State.PLAYING;
    }

    /** ESC: pause or resume while playing, or go back from the instructions screen. */
    public void escape() {
        if (state == State.INSTRUCTIONS) state = State.MENU;
        else togglePause();
    }

    /** ENTER key: select a menu option, or play the same mode again from a result screen. */
    public void nextAction() {
        switch (state) {
            case MENU:         selectMenu(); break;
            case INSTRUCTIONS: state = State.MENU; break;
            case WON:
            case GAME_OVER:
            case TIME_UP:      loadMode(); break;
            default: break;
        }
    }

    public void restartLevel() {
        if (state != State.MENU && state != State.INSTRUCTIONS) loadMode();
    }

    // ---------- getters used by the HUD and the panel ----------
    public State getState() { return state; }
    public Mode getMode() { return mode; }
    public String getModeKey() { return modeKey; }
    public Scenario getScenario() { return scenario; }
    public int getMenuIndex() { return menuIndex; }
    public int getDistanceMeters() { return (int) (distance / 10); }
    public int getRemainingSeconds() { return (remainingMs + 999) / 1000; }
    public int getElapsedSeconds() { return elapsedMs / 1000; }
    public boolean isNewBest() { return newBest; }
    public int getScrollOffset() { return isScrolling() ? (int) (distance % 40) : 0; }
    public List<Entity> getEntities() { return entities; }
    public Car getPlayer() { return player; }
    public ScoreManager getScore() { return score; }
    public HUD getHud() { return hud; }
    public SoundManager getSound() { return sound; }

    /** Best score of the highlighted menu option, or -1 for Instructions and Exit. */
    public int getMenuBest() {
        return menuIndex < MODE_KEYS.length ? score.getHighScore(MODE_KEYS[menuIndex]) : -1;
    }
}

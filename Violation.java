/** A traffic rule that was broken. Each one costs the player a life. Subclasses supply the explanation and the sound. */
public abstract class Violation {
    public abstract String getMessage();
    /** Path to a WAV file in the resources folder, e.g. "/sounds/buzzer.wav". */
    public abstract String getSoundFile();
}

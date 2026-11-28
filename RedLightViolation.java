public class RedLightViolation extends Violation {
    @Override public String getMessage() { return "Red light! -1 life. Stop behind the line when the light is red."; }
    @Override public String getSoundFile() { return "/sounds/buzzer.wav"; }
}

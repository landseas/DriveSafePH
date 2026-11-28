public class SwervingViolation extends Violation {
    @Override public String getMessage() { return "Swerving! -1 life. Keep to your lane and signal before changing lanes."; }
    @Override public String getSoundFile() { return "/sounds/sa_kanan.wav"; }
}

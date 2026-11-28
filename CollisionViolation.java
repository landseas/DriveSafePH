public class CollisionViolation extends Violation {
    @Override public String getMessage() { return "Collision! -1 life. Keep a safe distance from other vehicles."; }
    @Override public String getSoundFile() { return "/sounds/maiipit.wav"; }
}

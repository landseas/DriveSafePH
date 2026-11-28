public class PedestrianViolation extends Violation {
    @Override public String getMessage() { return "Hit a pedestrian! -1 life. Pedestrians have the right of way."; }
    @Override public String getSoundFile() { return "/sounds/ginagawa_mo.wav"; }
}

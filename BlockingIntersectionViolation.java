public class BlockingIntersectionViolation extends Violation {
    @Override public String getMessage() { return "Don't block the intersection! -1 life. Enter only if you can clear it."; }
    @Override public String getSoundFile() { return "/sounds/dont_block.wav"; }
}

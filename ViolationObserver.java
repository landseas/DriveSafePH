/** OBSERVER pattern: anything that wants to react to a violation implements this. */
public interface ViolationObserver {
    void onViolation(Violation v);
}

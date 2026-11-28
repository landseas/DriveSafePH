import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.awt.Toolkit;
import java.net.URL;

/** Observer that plays the sound of each violation. Uses WAV files, with a beep as fallback. */
public class SoundManager implements ViolationObserver {
    private boolean muted = false;

    @Override
    public void onViolation(Violation v) {
        play(v.getSoundFile());
    }

    private void play(String path) {
        if (muted) return;
        try {
            URL url = getClass().getResource(path);
            if (url == null) {                 // file missing: beep instead of crashing
                beep();
                return;
            }
            AudioInputStream in = AudioSystem.getAudioInputStream(url);
            Clip clip = AudioSystem.getClip();
            clip.open(in);
            clip.start();
        } catch (Exception e) {
            beep();
        }
    }

    private void beep() {
        try { Toolkit.getDefaultToolkit().beep(); } catch (Exception ignored) { }
    }

    public void toggleMute() { muted = !muted; }
    public boolean isMuted() { return muted; }
}

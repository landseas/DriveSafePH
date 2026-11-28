import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.awt.Toolkit;
import java.net.URL;

/**
 * Observer that plays the sound of each violation. Uses WAV files, with a beep as fallback.
 * It also plays looping background music for the whole game, separate from the violation sounds.
 */
public class SoundManager implements ViolationObserver {
    private boolean muted = false;

    private Clip music;                // the background music clip (null when not playing)
    private String musicPath;          // remembered so un-muting can start it again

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

    // ---------- background music ----------
    /** Plays a WAV file over and over until stopped. A missing file just means no music. */
    public void playMusic(String path) {
        musicPath = path;
        if (muted) return;
        if (music != null && music.isRunning()) return;     // already playing
        try {
            URL url = getClass().getResource(path);
            if (url == null) return;                        // no file: stay silent, no beep
            AudioInputStream in = AudioSystem.getAudioInputStream(url);
            music = AudioSystem.getClip();
            music.open(in);
            if (music.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl volume = (FloatControl) music.getControl(FloatControl.Type.MASTER_GAIN);
                volume.setValue(MUSIC_VOLUME);              // quieter so violation sounds stand out
            }
            music.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (Exception e) {
            music = null;
        }
    }

    public void stopMusic() {
        if (music != null) {
            music.stop();
            music.close();
            music = null;
        }
    }

    /** Music volume in decibels. 0 is full volume, more negative is quieter. */
    private static final float MUSIC_VOLUME = -10.0f;

    // ---------- mute ----------
    public void toggleMute() {
        muted = !muted;
        if (muted) stopMusic();                              // M silences the music too
        else if (musicPath != null) playMusic(musicPath);    // and brings it back
    }

    public boolean isMuted() { return muted; }
}

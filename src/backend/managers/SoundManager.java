package backend.managers;

import backend.data.PlayerData;
import javax.sound.sampled.*;
import java.net.URL;
import javax.swing.SwingUtilities; // Added for EDT checks

public class SoundManager {

    private Clip musicClip;
    private final URL[] soundURL = new URL[10];
    private boolean musicEnabled = true;
    private float volume = 1.0f;

    public SoundManager() {
        soundURL[0] = getClass().getResource("/resources/Music/loop.wav");
        soundURL[1] = getClass().getResource("/resources/Music/test2.wav");
        soundURL[2] = getClass().getResource("/resources/Music/test.wav");
        soundURL[3] = getClass().getResource("/resources/Music/Correct.wav");
        soundURL[4] = getClass().getResource("/resources/Music/Fail.wav");
        soundURL[5] = getClass().getResource("/resources/Music/buttonClick.wav");
        soundURL[6] = getClass().getResource("/resources/Music/stageClear.wav");
        soundURL[7] = getClass().getResource("/resources/Music/gameOver.wav");
    }

    // --- MUSIC ---

    public void setMusicEnabled(boolean enabled) {
        musicEnabled = enabled;
        if (!enabled && musicClip != null) {
            stopMusic(); // Ensure full stop
        }
    }

    public boolean isMusicEnabled() {
        return musicEnabled;
    }

    public boolean isPlaying() {
        return musicClip != null && musicClip.isRunning();
    }

    public void playMusic(int i) {
        if (!musicEnabled || i < 0 || i >= soundURL.length || soundURL[i] == null) {
            System.out.println("SoundManager: Skipping playMusic(" + i + ") - disabled or invalid.");
            return;
        }

        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> playMusic(i));
            return;
        }

        try {
            if (musicClip != null) {
                musicClip.stop();
                musicClip.close();
                musicClip = null;
            }

            AudioInputStream ais = AudioSystem.getAudioInputStream(soundURL[i]);
            musicClip = AudioSystem.getClip();
            musicClip.open(ais);
            setClipVolume(musicClip, volume);
            musicClip.loop(Clip.LOOP_CONTINUOUSLY);
            System.out.println("SoundManager: Playing music " + i);

        } catch (Exception e) {
            System.err.println("SoundManager: Error playing music " + i + ": " + e.getMessage());
            // Fallback: Try to reset clip
            if (musicClip != null) {
                try { musicClip.close(); } catch (Exception ex) { /* Ignore */ }
                musicClip = null;
            }
        }
    }

    public void stopMusic() {
        if (musicClip != null) {
            musicClip.stop();
            musicClip.close();
            musicClip = null; // Prevent reuse
            System.out.println("SoundManager: Stopped music");
        }
    }

    public void buttonClick() {
        playSE(5);
    }

    // ================= SOUND EFFECTS =================

    public void playSE(int i) {
        if (!musicEnabled || i < 0 || i >= soundURL.length || soundURL[i] == null) {
            System.out.println("SoundManager: Skipping playSE(" + i + ") - disabled or invalid.");
            return;
        }

        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> playSE(i));
            return;
        }

        try {
            AudioInputStream ais = AudioSystem.getAudioInputStream(soundURL[i]);
            Clip clip = AudioSystem.getClip();
            clip.open(ais);
            setClipVolume(clip, volume);
            clip.start();
            System.out.println("SoundManager: Playing SE " + i);

            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });

        } catch (Exception e) {
            System.err.println("SoundManager: Error playing SE " + i + ": " + e.getMessage());
        }
    }

    // --- VOLUME ---

    public void setVolume(float volume) {
        this.volume = Math.max(0.0f, Math.min(1.0f, volume));
        if (musicClip != null && musicClip.isOpen()) {
            setClipVolume(musicClip, this.volume);
        }
        if (backend.core.GameController.player != null) {
            backend.core.GameController.player.volume = this.volume;
        }
    }

    public float getVolume() {
        return volume;
    }

    private void setClipVolume(Clip clip, float vol) {
        try {
            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                float dB = (float) (Math.log(Math.max(vol, 0.0001f)) / Math.log(10.0) * 20.0);
                gainControl.setValue(Math.max(gainControl.getMinimum(), Math.min(gainControl.getMaximum(), dB)));
            } else {
                System.err.println("SoundManager: Volume control not supported.");
            }
        } catch (Exception e) {
            System.err.println("SoundManager: Error setting volume: " + e.getMessage());
        }
    }

    public void loadVolumeFromPlayer(PlayerData player) {
        if (player != null && player.volume >= 0.0f && player.volume <= 1.0f) {
            this.volume = player.volume;
        }
    }
    private boolean isReseting = false;
    public void resetAllClips() {
        if (isReseting) return;
        isReseting = true;

        stopMusic();
        System.out.println("SoundManager: Reset all clips");

        SwingUtilities.invokeLater(() -> isReseting = false);
    }
}
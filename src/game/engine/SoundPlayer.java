package game.engine;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class SoundPlayer {

    private static SoundPlayer instance;
    private final Map<String, byte[]> soundCache = new HashMap<>();
    private Clip backgroundMusicClip;
    private boolean soundEnabled = true;
    private String currentBackgroundMusic = null;

    private SoundPlayer() {
    }

    public static SoundPlayer getInstance() {
        if (instance == null) {
            instance = new SoundPlayer();
        }
        return instance;
    }

    private byte[] loadSound(String filename) {
        URL resource = getClass().getResource("/assets/sounds/" + filename);
        if (resource == null) {
            System.err.println("Could not find sound file: " + filename);
            return null;
        }

        try (BufferedInputStream bis = new BufferedInputStream(resource.openStream())) {
            return bis.readAllBytes();
        } catch (IOException e) {
            System.err.println("Error loading sound: " + filename);
            return null;
        }
    }

    public void playSound(String soundName) {
        if (!soundEnabled) return;

        byte[] soundData = soundCache.computeIfAbsent(soundName + ".wav", this::loadSound);
        if (soundData == null) return;

        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(
                    new java.io.ByteArrayInputStream(soundData)
            );
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            clip.start();

            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });
        } catch (Exception e) {
            System.err.println("Error playing sound: " + soundName);
        }
    }

    public void playSoundThenExecute(String soundName, Runnable action) {
        if (!soundEnabled) {
            action.run();
            return;
        }

        byte[] soundData = soundCache.computeIfAbsent(soundName + ".wav", this::loadSound);
        if (soundData == null) {
            action.run();
            return;
        }

        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(
                    new java.io.ByteArrayInputStream(soundData)
            );
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);

            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                    action.run();
                }
            });

            clip.start();
        } catch (Exception e) {
            System.err.println("Error playing sound: " + soundName);
            action.run();
        }
    }

    public void playBackgroundMusic(String soundName) {
        if (soundName.equals(currentBackgroundMusic) && backgroundMusicClip != null && backgroundMusicClip.isRunning()) {
            return;
        }

        stopBackgroundMusic();

        if (!soundEnabled) return;

        byte[] soundData = soundCache.computeIfAbsent(soundName + ".wav", this::loadSound);
        if (soundData == null) return;

        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(
                    new java.io.ByteArrayInputStream(soundData)
            );
            backgroundMusicClip = AudioSystem.getClip();
            backgroundMusicClip.open(audioStream);

            FloatControl volumeControl = (FloatControl) backgroundMusicClip.getControl(FloatControl.Type.MASTER_GAIN);
            volumeControl.setValue(-10.0f);

            backgroundMusicClip.loop(Clip.LOOP_CONTINUOUSLY);
            backgroundMusicClip.start();
            currentBackgroundMusic = soundName;
        } catch (Exception e) {
            System.err.println("Error playing background music: " + soundName);
        }
    }

    public void playLevelTheme(int levelNumber) {
        String theme = getLevelTheme(levelNumber);
        playBackgroundMusic(theme);
    }

    private String getLevelTheme(int levelNumber) {
        return switch (levelNumber) {
            case 1 -> "level_theme_1";
            default -> "level_theme_2";
        };
    }

    public void stopBackgroundMusic() {
        if (backgroundMusicClip != null) {
            backgroundMusicClip.stop();
            backgroundMusicClip.close();
            backgroundMusicClip = null;
            currentBackgroundMusic = null;
        }
    }

    public void setSoundEnabled(boolean enabled) {
        this.soundEnabled = enabled;
        if (!enabled) {
            stopBackgroundMusic();
        }
    }

    public boolean isSoundEnabled() {
        return soundEnabled;
    }
}
package game.engine;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Manages the sound effects and the background music for the game.
 * Implements the singleton pattern to ensure only one instance
 * exists throughout the application.
 *
 * @author Basel Dahach
 */
public class SoundPlayer {

    public static final float DEFAULT_VOLUME = -10.0f;
    private static SoundPlayer instance;
    private final Map<String, byte[]> soundCache = new HashMap<>();
    private Clip backgroundMusicClip;
    private boolean soundEnabled = true;
    private String currentBackgroundMusic = null;

    /**
     * Private constructor to enforce the singleton pattern.
     */
    private SoundPlayer() {
    }

    /**
     * Gets the single instance of soundPlayer.
     *
     * @return the single soundPlayer instance
     */
    public static SoundPlayer getInstance() {
        if (instance == null) {
            instance = new SoundPlayer();
        }
        return instance;
    }

    /**
     * Loads the sound data from a file into a byte array.
     *
     * @param filename the sound file to load
     * @return byte array containing sound data or null if error
     */
    private byte[] loadSound(String filename) {
        URL resource = getClass().getResource("/assets/sounds/" + filename);
        if (resource == null) {
            System.err.println("Could not find sound file: " + filename);
            return null;
        }

        try (BufferedInputStream bis = new BufferedInputStream(
                resource.openStream())) {
            return bis.readAllBytes();
        } catch (IOException e) {
            System.err.println("Error loading sound: " + filename);
            return null;
        }
    }

    /**
     * Plays a sound effect immediately.
     *
     * @param soundName the name of the sound to play
     */
    public void playSound(String soundName) {
        if (!soundEnabled) {
            return;
        }

        byte[] soundData = soundCache.computeIfAbsent(soundName + ".wav",
                this::loadSound);
        if (soundData == null) {
            return;
        }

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

    /**
     * Plays a sound then executes an action when the sound finishes.
     *
     * @param soundName the name of the sound to play
     * @param action the runnable to execute after sound completes
     */
    public void playSoundThenExecute(String soundName, Runnable action) {
        if (!soundEnabled) {
            action.run();
            return;
        }

        byte[] soundData = soundCache.computeIfAbsent(soundName + ".wav",
                this::loadSound);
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

    /**
     * Plays the background music on loop.
     * If the music is already playing it does nothing.
     *
     * @param soundName name of the background music
     */
    public void playBackgroundMusic(String soundName) {
        if (soundName.equals(currentBackgroundMusic)
                && backgroundMusicClip != null
                && backgroundMusicClip.isRunning()) {
            return;
        }

        stopBackgroundMusic();

        if (!soundEnabled) {
            return;
        }

        byte[] soundData = soundCache.computeIfAbsent(soundName
                + ".wav", this::loadSound);
        if (soundData == null) {
            return;
        }

        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(
                    new java.io.ByteArrayInputStream(soundData)
            );
            backgroundMusicClip = AudioSystem.getClip();
            backgroundMusicClip.open(audioStream);

            FloatControl volumeControl = (FloatControl)
                    backgroundMusicClip.getControl(FloatControl.
                            Type.MASTER_GAIN);
            volumeControl.setValue(DEFAULT_VOLUME);

            backgroundMusicClip.loop(Clip.LOOP_CONTINUOUSLY);
            backgroundMusicClip.start();
            currentBackgroundMusic = soundName;
        } catch (Exception e) {
            System.err.println("Error playing background music: " + soundName);
        }
    }

    /**
     * Plays the appropriate theme music for a game level.
     *
     * @param levelNumber is the level number
     */
    public void playLevelTheme(int levelNumber) {
        String theme = getLevelTheme(levelNumber);
        playBackgroundMusic(theme);
    }

    /**
     * Gets the theme music name for a specific level.
     *
     * @param levelNumber the level number
     * @return the name of the theme music for that level
     */
    private String getLevelTheme(int levelNumber) {
        return switch (levelNumber) {
            case 1, 2, 3 -> "level_theme_3";
            case 4, 5 -> "level_theme_1";
            case 6, 7, 8 -> "level_theme_4";
            default -> "level_theme_2";
        };
    }

    /**
     * Stops the current background music.
     */
    public void stopBackgroundMusic() {
        if (backgroundMusicClip != null) {
            backgroundMusicClip.stop();
            backgroundMusicClip.close();
            backgroundMusicClip = null;
            currentBackgroundMusic = null;
        }
    }

    /**
     * Enables or disables all sound output.
     *
     * @param enabled true to enable sound and false to disable
     */
    public void setSoundEnabled(boolean enabled) {
        this.soundEnabled = enabled;
        if (!enabled) {
            stopBackgroundMusic();
        }
    }

    /**
     * Checks if sound is currently enabled.
     *
     * @return true if sound is enabled and false if sound is disabled
     */
    public boolean isSoundEnabled() {
        return soundEnabled;
    }
}

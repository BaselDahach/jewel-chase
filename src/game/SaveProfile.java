package game;

import java.util.*;

/**
 * Save profile template that stores player name, scores for each level,
 * and last level they were on.
 * @author Basel Dahach
 */
public class SaveProfile {
    private String playerName;
    private int lastLevel;
    private Map<String, Integer> levelScores;

    /**
     * Instantiates a new Save profile.
     *
     * @param playerName        the player name
     * @param lastLevelUnlocked the last level unlocked
     */
    public SaveProfile(String playerName, int lastLevelUnlocked) {
        this.playerName = playerName;
        this.lastLevel = lastLevelUnlocked;
        this.levelScores = new HashMap<>();
    }

    /**
     * Gets player name.
     *
     * @return the player name
     */
    public String getPlayerName() {
        return playerName;
    }

    /**
     * Sets player name.
     *
     * @param playerName the player name
     */
    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    /**
     * Gets last level.
     *
     * @return the last level
     */
    public int getLastLevel() {
        return lastLevel;
    }

    /**
     * Sets last level.
     *
     * @param lastLevel the last level
     */
    public void setLastLevel(int lastLevel) {
        this.lastLevel = lastLevel;
    }

    /**
     * Sets level score.
     *
     * @param levelName the level name
     * @param score     the score
     */
    public void setLevelScore(String levelName, int score) {
        levelScores.put(levelName, score);
    }

    /**
     * Gets level score.
     *
     * @param levelName the level name
     * @return the level score
     */
    public int getLevelScore(String levelName) {
        return levelScores.getOrDefault(levelName, 0);
    }


    /**
     * Gets level scores.
     *
     * @return the level scores
     */
    public Map<String, Integer> getLevelScores() {
        return levelScores;
    }

    /**
     * gets string path of last level in Save.
     *
     * @return path
     */
    @Override
    public String toString() {
        return "levels/Level" + lastLevel + ".txt";
    }
}

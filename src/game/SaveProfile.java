package game;

import java.util.HashMap;
import java.util.Map;

public class SaveProfile {

    private String playerName;
    private int lastLevel;
    private Map<String, Integer> levelScores;

    public SaveProfile(String playerName, int lastLevelUnlocked) {
        this.playerName = playerName;
        this.lastLevel = lastLevelUnlocked;
        this.levelScores = new HashMap<>();
    }

    // Getter and setter for playerName
    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    // Getter and setter for lastLevelUnlocked
    public int getLastLevel() {
        return lastLevel;
    }

    public void setLastLevel(int lastLevel) {
        this.lastLevel = lastLevel;
    }

    // Get/set score for a specific level
    public void setLevelScore(String levelName, int score) {
        levelScores.put(levelName, score);
    }

    public int getLevelScore(String levelName) {
        return levelScores.getOrDefault(levelName, 0);
    }

    // Getter for all scores
    public Map<String, Integer> getLevelScores() {
        return levelScores;
    }

    public void setLevelScores(int level) {
        lastLevel = level;
    }

    @Override
    public String toString() {
        return "levels/Level" + lastLevel + ".txt";
    }
}
package game;

import java.io.*;
import java.util.*;

/**
 * Manages high scores for each level
 */
public class HighScoreTable {

    private static final int MAX_SCORES = 10;
    private static final String HIGHSCORE_DIR = "highscores/";

    private int levelNumber;
    private List<ScoreEntry> scores;

    public HighScoreTable(int levelNumber) {
        this.levelNumber = levelNumber;
        this.scores = new ArrayList<>();
        loadScores();
    }

    /**
     * Represents a single score entry
     */
    public static class ScoreEntry implements Comparable<ScoreEntry> {
        private String playerName;
        private int score;

        public ScoreEntry(String playerName, int score) {
            this.playerName = playerName;
            this.score = score;
        }

        public String getPlayerName() {
            return playerName;
        }

        public int getScore() {
            return score;
        }

        @Override
        public int compareTo(ScoreEntry other) {
            // Sort in descending order (highest score first)
            return Integer.compare(other.score, this.score);
        }
    }

    /**
     * Add a score to the table if it qualifies for top 10
     * @return true if the score was added, false otherwise
     */
    public boolean addScore(String playerName, int score) {
        ScoreEntry newEntry = new ScoreEntry(playerName, score);

        // If we have less than 10 scores, always add
        if (scores.size() < MAX_SCORES) {
            scores.add(newEntry);
            Collections.sort(scores);
            saveScores();
            return true;
        }

        // Check if this score beats the lowest score in top 10
        ScoreEntry lowestScore = scores.get(scores.size() - 1);
        if (score > lowestScore.getScore()) {
            scores.add(newEntry);
            Collections.sort(scores);
            scores.remove(scores.size() - 1); // Remove the now 11th score
            saveScores();
            return true;
        }

        return false;
    }

    /**
     * Get the list of top scores
     */
    public List<ScoreEntry> getScores() {
        return new ArrayList<>(scores);
    }

    /**
     * Load scores from file
     */
    private void loadScores() {
        File file = new File(HIGHSCORE_DIR + "level" + levelNumber + ".txt");

        if (!file.exists()) {
            return;
        }

        try (Scanner in = new Scanner(file)) {
            while (in.hasNextLine()) {
                String line = in.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split(",");
                if (parts.length == 2) {
                    String name = parts[0];
                    int score = Integer.parseInt(parts[1]);
                    scores.add(new ScoreEntry(name, score));
                }
            }
            Collections.sort(scores);
        } catch (Exception e) {
            System.out.println("Error loading high scores: " + e.getMessage());
        }
    }

    /**
     * Save scores to file
     */
    private void saveScores() {
        File dir = new File(HIGHSCORE_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try (PrintWriter out = new PrintWriter(HIGHSCORE_DIR + "level" + levelNumber + ".txt")) {
            for (ScoreEntry entry : scores) {
                out.println(entry.getPlayerName() + "," + entry.getScore());
            }
        } catch (Exception e) {
            System.out.println("Error saving high scores: " + e.getMessage());
        }
    }

    /**
     * Check if a score would qualify for the high score table
     */
    public boolean wouldQualify(int score) {
        if (scores.size() < MAX_SCORES) {
            return true;
        }
        return score > scores.get(scores.size() - 1).getScore();
    }
}
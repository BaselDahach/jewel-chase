package game;

import java.util.*;

/**
 * Manages high scores for each level by reading from all player profiles.
 */
public class HighScoreTable {
    private static final int MAX_SCORES = 10;

    private int levelNumber;
    private List<SaveProfile> topProfiles;

    /**
     * Constructor for High score table.
     * @param levelNumber Level receiving the scores
     * @param allProfiles list of user profiles
     */
    public HighScoreTable(int levelNumber, List<SaveProfile> allProfiles) {
        this.levelNumber = levelNumber;
        this.topProfiles = new ArrayList<>();
        loadScoresFromProfiles(allProfiles);
    }

    /**
     * Load scores from all player profiles.
     * @param allProfiles list of profiles
     */
    private void loadScoresFromProfiles(List<SaveProfile> allProfiles) {
        String levelKey = "Level" + levelNumber;

        // Filter profiles that have a score for this level
        for (SaveProfile profile : allProfiles) {
            int score = profile.getLevelScore(levelKey);

            // Only add if they have a score for this level
            if (score > 0) {
                topProfiles.add(profile);
            }
        }

        // Sort by score for this level (highest first) and keep only top 10
        topProfiles.sort((a, b) ->
                Integer.compare(b.getLevelScore(levelKey),
                        a.getLevelScore(levelKey))
        );

        if (topProfiles.size() > MAX_SCORES) {
            topProfiles = new ArrayList<>(topProfiles.subList(0, MAX_SCORES));
        }
    }

    /**
     * Get the list of top profiles.
     * @return list of profiles
     */
    public List<SaveProfile> getTopProfiles() {
        return new ArrayList<>(topProfiles);
    }

    /**
     * Get the level number this table is for.
     * @return level number
     */
    public int getLevelNumber() {
        return levelNumber;
    }
}

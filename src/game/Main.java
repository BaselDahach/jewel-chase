package game;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * JavaFX Main menu layout that navigates through the save profiles,
 * and handles initializing the game.
 */

public class Main extends Application {
    private static final int VBOX_INIT = 20;
    private static final int VBOX_INSET = 50;
    private static final int VBOX_X = 600;
    private static final int VBOX_Y1 = 600;
    private static final int VBOX_Y2 = 700;
    private static final int TITLE_FONT = 36;
    private static final int FONT_SIZE = 16;
    private static final int NUM_PROFILES = 10;


    /** List of all saves. */
    private List<SaveProfile> allProfiles;

    /**
     * Setups the main menu stage, and gives the 3 options:
     * starting the game,
     * booting up the high score table,
     * or exiting.
     * @param stage the primary stage for this application, onto which
     * the application scene can be set.
     * Applications may create other stages, if needed, but they will not be
     * primary stages.
     */
    @Override
    public void start(Stage stage) {
        // Load all profiles at startup
        loadAllProfiles();

        VBox root = new VBox(VBOX_INIT);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(VBOX_INSET));

        // Logo (you'll need to provide the image path)
        try {
            Image logo = new Image("/assets/logo.png");
            ImageView logoView = new ImageView(logo);
            logoView.setFitWidth(200);
            logoView.setPreserveRatio(true);
            root.getChildren().add(logoView);
        } catch (Exception e) {
            // If logo doesn't exist, skip it
            System.out.println("Logo not found at /assets/logo.png");
        }

        // Title
        Text title = new Text("Jewel Chase");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 48));

        Text subtitle = new Text("Group 3");
        subtitle.setFont(Font.font("Arial", TITLE_FONT));

        // Buttons
        Button startButton = new Button("Start Game");
        Button highScoreButton = new Button("High Score Board");
        Button exitButton = new Button("Exit Game");

        // Button actions
        startButton.setOnAction(e -> showProfileSelection(stage));
        highScoreButton.setOnAction(e -> showHighScoreMenu(stage));
        exitButton.setOnAction(e -> stage.close());

        root.getChildren().addAll(title, subtitle, startButton,
                highScoreButton, exitButton);

        Scene scene = new Scene(root, VBOX_X, VBOX_Y2);
        stage.setTitle("Jewel Chase - Main Menu");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Load all profiles into memory..
     */
    private void loadAllProfiles() {
        allProfiles = new ArrayList<>();
        for (int i = 1; i <= NUM_PROFILES; i++) {
            allProfiles.add(loadProfile(i));
        }
    }

    /**
     * Get all profiles.
     * @return list of all profiles
     */
    public List<SaveProfile> getAllProfiles() {
        return new ArrayList<>(allProfiles);
    }

    /**
     * Get a specific profile by number (1-indexed).
     * @param profileNum number of the profile
     * @return returns the numbered profile
     */
    public SaveProfile getProfile(int profileNum) {
        if (profileNum >= 1 && profileNum <= allProfiles.size()) {
            return allProfiles.get(profileNum - 1);
        }
        return new SaveProfile("Player" + profileNum, 1);
    }

    /**
     * Shows the profile selection screen with delete buttons.
     * @param stage primary stage for this application
     */
    private void showProfileSelection(Stage stage) {
        VBox root = new VBox(VBOX_INIT);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(VBOX_INSET));

        Text title = new Text("Select Profile");
        title.setFont(Font.font("Arial", FontWeight.BOLD, TITLE_FONT));
        root.getChildren().add(title);

        for (int i = 1; i <= NUM_PROFILES; i++) {
            int profileNum = i;
            SaveProfile profile = getProfile(profileNum);

            HBox profileRow = new HBox(10);
            profileRow.setAlignment(Pos.CENTER);

            Button profileButton = new Button("Profile "
                    + i + ": " + profile.getPlayerName());
            profileButton.setPrefWidth(250);
            profileButton.setOnAction(e -> selectProfile(stage, profileNum));

            Button deleteButton = new Button("Delete");
            deleteButton.setOnAction(e -> deleteProfile(stage, profileNum));

            profileRow.getChildren().addAll(profileButton, deleteButton);
            root.getChildren().add(profileRow);
        }

        Button backButton = new Button("Back to Main Menu");
        backButton.setOnAction(e -> start(stage));
        root.getChildren().add(backButton);

        stage.setScene(new Scene(root, VBOX_X, VBOX_Y2));
    }

    /**
     * Deletes a profile and resets it to default.
     * @param stage primary stage for this application
     * @param profileNum profile number to delete
     */
    private void deleteProfile(Stage stage, int profileNum) {
        // Delete the save file
        File saveFile = new File("saves/profile" + profileNum + ".txt");
        if (saveFile.exists()) {
            saveFile.delete();
        }

        // Also delete any save game files for this profile
        File savesDir = new File("saves");
        if (savesDir.exists()) {
            File[] saveFiles = savesDir.listFiles((dir, name) ->
                    name.startsWith("profile" + profileNum + "_level") && name.endsWith("_save.txt"));
            if (saveFiles != null) {
                for (File file : saveFiles) {
                    file.delete();
                }
            }
        }

        // Reset to default profile in memory
        SaveProfile defaultProfile = new SaveProfile("Player" + profileNum, 1);
        allProfiles.set(profileNum - 1, defaultProfile);

        // Refresh the profile selection screen
        showProfileSelection(stage);
    }

    /**
     * Handles profile selection - prompts for name if new profile, shows level selection otherwise.
     * @param stage primary stage for this application
     * @param profileNum Profile that was selected
     */
    private void selectProfile(Stage stage, int profileNum) {
        File saveFile = new File("saves/profile" + profileNum + ".txt");
        SaveProfile profile = getProfile(profileNum);

        if (!saveFile.exists()) {
            showNameInput(stage, profileNum);
        } else {
            showLevelSelection(stage, profile, profileNum);
        }
    }

    /**
     * Shows level selection screen for a profile.
     * @param stage primary stage for this application
     * @param profile selected profile
     * @param profileNum profile number
     */
    private void showLevelSelection(Stage stage, SaveProfile profile, int profileNum) {
        VBox root = new VBox(VBOX_INIT);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(VBOX_INSET));

        Text title = new Text(profile.getPlayerName() + " - Select Level");
        title.setFont(Font.font("Arial", FontWeight.BOLD, TITLE_FONT));
        root.getChildren().add(title);

        Text instruction = new Text("Choose a level to play:");
        instruction.setFont(Font.font("Arial", FONT_SIZE));
        root.getChildren().add(instruction);

        // Add buttons for each unlocked level
        int lastLevel = profile.getLastLevel();
        for (int i = 1; i <= lastLevel; i++) {
            int levelNum = i;
            File levelFile = new File("levels/Level" + levelNum + ".txt");

            if (levelFile.exists()) {
                String levelKey = "Level" + levelNum;
                int levelScore = profile.getLevelScore(levelKey);

                Button levelButton = new Button("Level " + levelNum +
                        " (High Score: " + levelScore + ")");
                levelButton.setOnAction(e -> launchGameAtLevel(stage, profile, profileNum, levelNum));
                root.getChildren().add(levelButton);
            }
        }

        Button backButton = new Button("Back to Profile Selection");
        backButton.setOnAction(e -> showProfileSelection(stage));
        root.getChildren().add(backButton);

        stage.setScene(new Scene(root, VBOX_X, VBOX_Y2));
    }

    /**
     * Launch the game at a specific level.
     * @param stage primary stage for this application
     * @param profile player profile
     * @param profileNum profile number
     * @param levelNum level to start at
     */
    private void launchGameAtLevel(Stage stage, SaveProfile profile, int profileNum, int levelNum) {
        File saveFile = new File("saves/profile" + profileNum + "_level" + levelNum + "_save.txt");

        if (saveFile.exists()) {
            showContinueDialog(stage, profile, profileNum, levelNum, saveFile);
        } else {
            startGame(stage, profile, profileNum, levelNum, null);
        }
    }

    /**
     * Shows a dialog to enter player name.
     * @param profileNum Profile to be setup
     * @param stage primary stage for this application
     */
    private void showNameInput(Stage stage, int profileNum) {
        VBox root = new VBox(VBOX_INIT);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(VBOX_INSET));

        Text prompt = new Text("Enter Your Name:");
        prompt.setFont(Font.font("Arial", FontWeight.BOLD, TITLE_FONT));

        TextField nameField = new TextField();
        nameField.setPromptText("Player Name");
        nameField.setMaxWidth(300);

        Button confirmButton = new Button("Start Game");
        Button cancelButton = new Button("Cancel");

        confirmButton.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                name = "Player" + profileNum;
            }
            SaveProfile profile = new SaveProfile(name, 1);
            saveProfile(profileNum, profile);
            // Update in-memory list
            allProfiles.set(profileNum - 1, profile);
            launchGame(stage, profile, profileNum);
        });

        cancelButton.setOnAction(e -> showProfileSelection(stage));

        root.getChildren().addAll(prompt, nameField,
                confirmButton, cancelButton);

        stage.setScene(new Scene(root, VBOX_X, VBOX_X));
    }

    /**
     * Loads the SaveProfile from file, including per-level scores.
     * @param num profile number
     * @return profile class
     */
    public SaveProfile loadProfile(int num) {
        File file = new File("saves/profile" + num + ".txt");

        if (!file.exists()) {
            return new SaveProfile("Player" + num, 1);
        }

        try (Scanner in = new Scanner(file)) {
            String playerName = in.nextLine();
            int lastLevelUnlocked = Integer.parseInt(in.nextLine());

            // Check if the saved level exists, if not reset to 1
            File levelFile = new File("levels/Level"
                    + lastLevelUnlocked + ".txt");
            if (!levelFile.exists()) {
                lastLevelUnlocked = 1;
            }

            SaveProfile profile = new SaveProfile(playerName,
                    lastLevelUnlocked);

            while (in.hasNextLine()) {
                String line = in.nextLine().trim();
                String[] parts = line.split(" ");
                if (parts.length == 2) {
                    String levelName = parts[0];
                    int score = Integer.parseInt(parts[1]);
                    profile.setLevelScore(levelName, score);
                }
            }
            return profile;
        } catch (Exception e) {
            return new SaveProfile("Player" + num, 1);
        }
    }

    /**
     * Saves a SaveProfile to file, including per-level scores.
     * @param num profile number
     * @param profile profile class
     */
    public void saveProfile(int num, SaveProfile profile) {
        try (PrintWriter out = new PrintWriter(
                "saves/profile" + num + ".txt")) {
            out.println(profile.getPlayerName());
            out.println(profile.getLastLevel());
            for (Map.Entry<String, Integer> entry
                    : profile.getLevelScores().entrySet()) {
                out.println(entry.getKey() + " " + entry.getValue());
            }

            // Update in-memory list
            if (num >= 1 && num <= allProfiles.size()) {
                allProfiles.set(num - 1, profile);
            }
        } catch (Exception ignored) { }
    }

    /**
     * Boot up the menu for showing high score tables.
     * lets you pick a level.
     * @param stage high score stage to display
     */
    private void showHighScoreMenu(Stage stage) {
        VBox root = new VBox(VBOX_INIT);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(VBOX_INSET));

        Text title = new Text("High Score Board");
        title.setFont(Font.font("Arial", FontWeight.BOLD, TITLE_FONT));
        root.getChildren().add(title);

        Text instruction = new Text("Select a level to view:");
        instruction.setFont(Font.font("Arial", FONT_SIZE));
        root.getChildren().add(instruction);

        // Add buttons for each level (you can adjust this range)
        for (int i = 1; i <= 10; i++) {
            int levelNum = i;
            File levelFile = new File("levels/Level" + levelNum + ".txt");

            if (levelFile.exists()) {
                Button levelButton = new Button("Level " + levelNum);
                levelButton.setOnAction(
                        e -> showHighScoresForLevel(stage, levelNum));
                root.getChildren().add(levelButton);
            }
        }

        Button backButton = new Button("Back to Main Menu");
        backButton.setOnAction(e -> start(stage));
        root.getChildren().add(backButton);

        stage.setScene(new Scene(root, VBOX_X, VBOX_Y1));
    }

    /**
     * Shows high scores for a specific level.
     * @param stage primary stage for this application
     * @param levelNum level to get scores for
     */
    private void showHighScoresForLevel(Stage stage, int levelNum) {
        VBox root = new VBox(VBOX_INIT);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(VBOX_INSET));

        Text title = new Text("Level " + levelNum + " - High Scores");
        title.setFont(Font.font("Arial", FontWeight.BOLD, TITLE_FONT));
        root.getChildren().add(title);

        HighScoreTable highScoreTable =
                new HighScoreTable(levelNum, allProfiles);
        List<SaveProfile> topProfiles = highScoreTable.getTopProfiles();
        String levelKey = "Level" + levelNum;

        if (topProfiles.isEmpty()) {
            Text noScores = new Text("No scores yet!");
            noScores.setFont(Font.font("Arial", FONT_SIZE));
            root.getChildren().add(noScores);
        } else {
            for (int i = 0; i < topProfiles.size(); i++) {
                SaveProfile profile = topProfiles.get(i);
                Text scoreText = new Text((i + 1)
                        + ". " + profile.getPlayerName()
                        + " - " + profile.getLevelScore(levelKey));
                scoreText.setFont(Font.font("Arial", FONT_SIZE));
                root.getChildren().add(scoreText);
            }
        }

        Button backButton = new Button("Back");
        backButton.setOnAction(e -> showHighScoreMenu(stage));
        root.getChildren().add(backButton);

        stage.setScene(new Scene(root, VBOX_X, VBOX_Y1));
    }

    private void showContinueDialog(Stage stage, SaveProfile profile, int profileNum, int levelNum, File saveFile) {
        Stage dialogStage = new Stage();
        dialogStage.initOwner(stage);
        dialogStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);

        VBox menu = new VBox(20);
        menu.setAlignment(Pos.CENTER);
        menu.setPadding(new Insets(50));

        Text title = new Text("Continue or Start New?");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        Button continueButton = new Button("Continue Saved Game");
        Button newGameButton = new Button("Start New Game");
        Button cancelButton = new Button("Cancel");

        continueButton.setOnAction(e -> {
            dialogStage.close();
            startGame(stage, profile, profileNum, levelNum, saveFile.getPath());
        });

        newGameButton.setOnAction(e -> {
            dialogStage.close();
            saveFile.delete();
            startGame(stage, profile, profileNum, levelNum, null);
        });

        cancelButton.setOnAction(e -> dialogStage.close());

        menu.getChildren().addAll(title, continueButton, newGameButton, cancelButton);
        dialogStage.setScene(new Scene(menu, 400, 300));
        dialogStage.showAndWait();
    }

    private void startGame(Stage stage, SaveProfile profile, int profileNum, int levelNum, String saveFilePath) {
        try {
            int originalLastLevel = profile.getLastLevel();
            profile.setLastLevel(levelNum);

            Game game = new Game(stage, profile, profileNum, this);
            game.setSaveFilePath(saveFilePath);
            game.start();

            profile.setLastLevel(originalLastLevel);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    /**
     * Initiates a game file and boots up the SaveProfile.
     * @param stage primary stage for this application
     * @param profile Profile to score for
     * @param profileNum Profile number
     */
    private void launchGame(Stage stage, SaveProfile profile, int profileNum) {
        try {
            Game game = new Game(stage, profile, profileNum, this);
            game.start();
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Launch the main menu.
     * @param args Launch the program upon pressing play
     */
    public static void main(String[] args) {
        launch();
    }
}

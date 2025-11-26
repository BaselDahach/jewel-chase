package game;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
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
 * JavaFX Main menu layout that navigates through the save profiles and handles initialising the game
 */
public class Main extends Application {
    private List<SaveProfile> allProfiles;

    /**
     * Setups the main menu stage, and gives the 3 options of either starting the game, booting up the high
     * score table, or exiting.
     *
     * @param stage the primary stage for this application, onto which
     * the application scene can be set.
     * Applications may create other stages, if needed, but they will not be
     * primary stages.
     */
    @Override
    public void start(Stage stage) {
        // Load all profiles at startup
        loadAllProfiles();

        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(50));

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
        subtitle.setFont(Font.font("Arial", 20));

        // Buttons
        Button startButton = new Button("Start Game");
        Button highScoreButton = new Button("High Score Board");
        Button exitButton = new Button("Exit Game");

        // Button actions
        startButton.setOnAction(e -> showProfileSelection(stage));
        highScoreButton.setOnAction(e -> showHighScoreMenu(stage));
        exitButton.setOnAction(e -> stage.close());

        root.getChildren().addAll(title, subtitle, startButton, highScoreButton, exitButton);

        Scene scene = new Scene(root, 600, 700);
        stage.setTitle("Jewel Chase - Main Menu");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Load all profiles into memory
     */
    private void loadAllProfiles() {
        allProfiles = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            allProfiles.add(loadProfile(i));
        }
    }

    /**
     * Get all profiles
     */
    public List<SaveProfile> getAllProfiles() {
        return new ArrayList<>(allProfiles);
    }

    /**
     * Get a specific profile by number (1-indexed)
     */
    public SaveProfile getProfile(int profileNum) {
        if (profileNum >= 1 && profileNum <= allProfiles.size()) {
            return allProfiles.get(profileNum - 1);
        }
        return new SaveProfile("Player" + profileNum, 1);
    }

    /**
     * Shows the profile selection screen
     */
    private void showProfileSelection(Stage stage) {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(50));

        Text title = new Text("Select Profile");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        root.getChildren().add(title);

        for (int i = 1; i <= 10; i++) {
            int profileNum = i;
            SaveProfile profile = getProfile(profileNum);
            Button profileButton = new Button("Profile " + i + ": " + profile.getPlayerName());
            profileButton.setOnAction(e -> selectProfile(stage, profileNum));
            root.getChildren().add(profileButton);
        }

        Button backButton = new Button("Back to Main Menu");
        backButton.setOnAction(e -> start(stage));
        root.getChildren().add(backButton);

        stage.setScene(new Scene(root, 400, 700));
    }

    /**
     * Handles profile selection - prompts for name if new profile
     */
    private void selectProfile(Stage stage, int profileNum) {
        SaveProfile profile = getProfile(profileNum);

        // Check if this is a new profile (default name)
        if (profile.getPlayerName().equals("Player" + profileNum)) {
            showNameInput(stage, profileNum);
        } else {
            launchGame(stage, profile, profileNum);
        }
    }

    /**
     * Shows a dialog to enter player name
     */
    private void showNameInput(Stage stage, int profileNum) {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(50));

        Text prompt = new Text("Enter Your Name:");
        prompt.setFont(Font.font("Arial", FontWeight.BOLD, 24));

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

        root.getChildren().addAll(prompt, nameField, confirmButton, cancelButton);

        stage.setScene(new Scene(root, 400, 300));
    }

    /**
     * Loads the SaveProfile from file, including per-level scores.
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
            File levelFile = new File("levels/Level" + lastLevelUnlocked + ".txt");
            if (!levelFile.exists()) {
                lastLevelUnlocked = 1;
            }

            SaveProfile profile = new SaveProfile(playerName, lastLevelUnlocked);

            while (in.hasNextLine()) {
                String line = in.nextLine().trim();
                if (line.isEmpty()) continue;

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
     */
    public void saveProfile(int num, SaveProfile profile) {
        try (PrintWriter out = new PrintWriter("saves/profile" + num + ".txt")) {
            out.println(profile.getPlayerName());
            out.println(profile.getLastLevel());

            for (Map.Entry<String, Integer> entry : profile.getLevelScores().entrySet()) {
                out.println(entry.getKey() + " " + entry.getValue());
            }

            // Update in-memory list
            if (num >= 1 && num <= allProfiles.size()) {
                allProfiles.set(num - 1, profile);
            }
        } catch (Exception ignored) {}
    }

    /**
     * Boot up the menu for showing high score tables, which lets you pick a level
     * @param stage high score stage to display
     */
    private void showHighScoreMenu(Stage stage) {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(50));

        Text title = new Text("High Score Board");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        root.getChildren().add(title);

        Text instruction = new Text("Select a level to view:");
        instruction.setFont(Font.font("Arial", 16));
        root.getChildren().add(instruction);

        // Add buttons for each level (you can adjust this range)
        for (int i = 1; i <= 10; i++) {
            int levelNum = i;
            File levelFile = new File("levels/Level" + levelNum + ".txt");

            if (levelFile.exists()) {
                Button levelButton = new Button("Level " + levelNum);
                levelButton.setOnAction(e -> showHighScoresForLevel(stage, levelNum));
                root.getChildren().add(levelButton);
            }
        }

        Button backButton = new Button("Back to Main Menu");
        backButton.setOnAction(e -> start(stage));
        root.getChildren().add(backButton);

        stage.setScene(new Scene(root, 400, 600));
    }

    /**
     * Shows high scores for a specific level
     */
    private void showHighScoresForLevel(Stage stage, int levelNum) {
        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(50));

        Text title = new Text("Level " + levelNum + " - High Scores");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        root.getChildren().add(title);

        HighScoreTable highScoreTable = new HighScoreTable(levelNum, allProfiles);
        List<SaveProfile> topProfiles = highScoreTable.getTopProfiles();
        String levelKey = "Level" + levelNum;

        if (topProfiles.isEmpty()) {
            Text noScores = new Text("No scores yet!");
            noScores.setFont(Font.font("Arial", 16));
            root.getChildren().add(noScores);
        } else {
            for (int i = 0; i < topProfiles.size(); i++) {
                SaveProfile profile = topProfiles.get(i);
                Text scoreText = new Text((i + 1) + ". " + profile.getPlayerName() +
                        " - " + profile.getLevelScore(levelKey));
                scoreText.setFont(Font.font("Arial", 16));
                root.getChildren().add(scoreText);
            }
        }

        Button backButton = new Button("Back");
        backButton.setOnAction(e -> showHighScoreMenu(stage));
        root.getChildren().add(backButton);

        stage.setScene(new Scene(root, 400, 600));
    }

    /**
     * Initiates a game file and boots up the SaveProfile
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
     */
    public static void main(String[] args) {
        launch();
    }
}
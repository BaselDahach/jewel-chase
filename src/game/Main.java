package game;

import game.engine.Renderer;
import game.engine.SoundPlayer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.scene.control.ScrollPane;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.*;

/**
 * The main class for the Jewel Chase game.
 * Handles the user interface for menus, profile management,
 * level selection and game launching.
 *
 * @author Basel Dahach
 */
public class Main extends Application {
    private static final int VBOX_INIT = 20;
    private static final int VBOX_INSET = 50;
    private static final int SCENE_WIDTH = 1000;
    private static final int SCENE_HEIGHT = 900;
    public static final int FONT_SIZE = 12;
    public static final int VBOX_SPACING = 20;
    public static final int HBOX_SPACING = 10;
    public static final int LEVELS = 10;
    public static final int NAME_WIDTH = 300;
    public static final int PROFILE_WIDTH = 600;
    public static final int PROFILE_SPACING = 10;
    public static final int ROOT_SPACING = 10;

    private List<SaveProfile> allProfiles;
    private List<Integer> profileNumbers;
    private SoundPlayer sound;

    /**
     * Starts the JavaFX application and shows the main menu.
     *
     * @param stage primary stage for this application
     */
    @Override
    public void start(Stage stage) {
        Font.loadFont(getClass().getResourceAsStream(
                "/assets/styles/PressStart2P.ttf"), FONT_SIZE);

        sound = SoundPlayer.getInstance();
        loadAllProfiles();

        VBox rootBox = new VBox(VBOX_SPACING);
        rootBox.setAlignment(Pos.CENTER);

        ImageView logoView = new ImageView(new Image("/assets/logo.png"));
        logoView.setPreserveRatio(true);

        Text title = new Text("Jewel Chase");
        title.getStyleClass().add("title-text");

        Text subtitle = new Text("Group 3");
        subtitle.getStyleClass().add("subtitle-text");

        Button startButton = new Button("Start Game");
        Button highScoreButton = new Button("High Score Board");
        Button exitButton = new Button("Exit Game");

        setupButtonSounds(startButton);
        setupButtonSounds(highScoreButton);
        setupButtonSounds(exitButton);

        startButton.setOnAction(e -> {
            sound.playSound("menu_click");
            showProfileSelection(stage);
        });

        highScoreButton.setOnAction(e -> {
            sound.playSound("menu_click");
            showHighScoreMenu(stage);
        });

        exitButton.setOnAction(e -> {
            sound.playSoundThenExecute("menu_exit", Platform::exit);
        });

        ImageView muteButton = createMuteButton();

        HBox topRight = new HBox(HBOX_SPACING);
        topRight.setAlignment(Pos.TOP_RIGHT);
        topRight.setPadding(new Insets(VBOX_SPACING));
        topRight.getChildren().add(muteButton);

        BorderPane root = new BorderPane();
        root.setCenter(rootBox);
        root.setTop(topRight);

        Button creditsButton = new Button("Credits");
        setupButtonSounds(creditsButton);

        creditsButton.setOnAction(e -> {
            sound.playSound("menu_click");
            try {
                showCredits(stage);
            } catch (FileNotFoundException ex) {
                throw new RuntimeException(ex);
            }
        });

        rootBox.getChildren().addAll(
                logoView,
                title,
                subtitle,
                startButton,
                highScoreButton,
                creditsButton,
                exitButton
        );

        Scene scene = new Scene(root, SCENE_WIDTH, SCENE_HEIGHT);
        scene.getStylesheets().add(Objects.requireNonNull(getClass()
                .getResource("/assets/styles/jewelchase.css"))
                .toExternalForm());
        stage.setScene(scene);
        stage.show();

        sound.playBackgroundMusic("menu_music");
    }

    /**
     * Sets up the sound effects for the button hover and focus events.
     *
     * @param button the button to set up the sounds for
     */
    private void setupButtonSounds(Button button) {
        button.setOnMouseEntered(_ -> sound
                .playSound("menu_navigate"));
        button.focusedProperty().addListener((obs,
                                              wasFocused,
                                              isNowFocused) -> {
            if (isNowFocused) {
                sound.playSound("menu_navigate");
            }
        });
    }

    /**
     * Creates a mute button for toggling the sound.
     *
     * @return the mute button as an image view
     */
    private ImageView createMuteButton() {
        return Renderer.createMuteButton(sound, () -> sound
                .playBackgroundMusic("menu_music"));
    }

    /**
     * Loads all the saved profiles from the saves directory.
     */
    private void loadAllProfiles() {
        allProfiles = new ArrayList<>();
        profileNumbers = new ArrayList<>();

        File savesDir = new File("saves");
        if (!savesDir.exists()) {
            savesDir.mkdirs();
            return;
        }

        File[] files = savesDir.listFiles((dir, name) ->
                name.matches("profile\\d+\\.txt"));

        if (files != null) {
            for (File file : files) {
                String filename = file.getName();
                String numStr = filename.replace("profile",
                        "").replace(".txt", "");
                try {
                    int profileNum = Integer.parseInt(numStr);
                    SaveProfile profile = loadProfile(profileNum);
                    allProfiles.add(profile);
                    profileNumbers.add(profileNum);
                } catch (NumberFormatException e) {

                }
            }
        }
        //Sort profiles by the number
        for (int i = 0; i < profileNumbers.size(); i++) {
            for (int j = i + 1; j < profileNumbers.size(); j++) {
                if (profileNumbers.get(i) > profileNumbers.get(j)) {
                    int tempNum = profileNumbers.get(i);
                    profileNumbers.set(i, profileNumbers.get(j));
                    profileNumbers.set(j, tempNum);

                    SaveProfile tempProfile = allProfiles.get(i);
                    allProfiles.set(i, allProfiles.get(j));
                    allProfiles.set(j, tempProfile);
                }
            }
        }
    }

    /**
     * Shows the credits screen.
     *
     * @param stage the current stage
     * @throws FileNotFoundException if credits.txt is not found
     */
    private void showCredits(Stage stage) throws FileNotFoundException {
        VBox root = new VBox(ROOT_SPACING);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(VBOX_INSET));

        Text title = new Text("Credits");
        title.getStyleClass().add("title-text");
        root.getChildren().add(title);

        Scanner scanner = new Scanner(new File("credits.txt"));
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                Text creditLine = new Text(line);
                creditLine.setStyle("-fx-fill: white; -fx-font-family: "
                        + "'Press Start 2P'; -fx-font-size: 12px;");
                root.getChildren().add(creditLine);
            }
        }
        scanner.close();

        Button backButton = new Button("Back to Main Menu");
        setupButtonSounds(backButton);
        backButton.setOnAction(e -> {
            sound.playSound("menu_click");
            start(stage);
        });
        root.getChildren().add(backButton);

        Scene scene = new Scene(root, SCENE_WIDTH, SCENE_HEIGHT);
        scene.getStylesheets().add(Objects.requireNonNull(getClass()
                .getResource("/assets/styles/jewelchase.css"))
                .toExternalForm());
        stage.setScene(scene);
    }

    /**
     * Gets all the loaded profiles.
     *
     * @return a copy of all profile lists
     */
    public List<SaveProfile> getAllProfiles() {
        return new ArrayList<>(allProfiles);
    }

    /**
     * Gets a specific profile by number.
     *
     * @param profileNum the profile number
     * @return the profile or a default profile
     */
    public SaveProfile getProfile(int profileNum) {
        for (int i = 0; i < profileNumbers.size(); i++) {
            if (profileNumbers.get(i) == profileNum) {
                return allProfiles.get(i);
            }
        }
        return new SaveProfile("Player" + profileNum, 1);
    }

    /**
     * Shows the profile selection screen.
     *
     * @param stage the current stage
     */
    private void showProfileSelection(Stage stage) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(VBOX_INSET));

        Text title = new Text("Select Profile");
        title.getStyleClass().add("title-text");

        VBox topBox = new VBox(VBOX_INIT);
        topBox.setAlignment(Pos.CENTER);
        topBox.getChildren().add(title);
        root.setTop(topBox);

        root.setCenter(createScrollableProfileList(stage));

        VBox bottomBox = new VBox(VBOX_INIT);
        bottomBox.setAlignment(Pos.CENTER);

        Button createNewButton = new Button("Create New Profile");
        Button backButton = new Button("Back to Main Menu");

        setupButtonSounds(createNewButton);
        setupButtonSounds(backButton);

        createNewButton.setOnAction(e -> {
            sound.playSound("menu_click");
            createNewProfile(stage);
        });

        backButton.setOnAction(e -> {
            sound.playSound("menu_click");
            start(stage);
        });

        bottomBox.getChildren().addAll(createNewButton, backButton);
        root.setBottom(bottomBox);

        Scene scene = new Scene(root, SCENE_WIDTH, SCENE_HEIGHT);
        scene.getStylesheets().add(Objects.requireNonNull(getClass()
                .getResource("/assets/styles/jewelchase.css"))
                .toExternalForm());
        stage.setScene(scene);
    }

    /**
     * Creates the content for the profile list.
     *
     * @param stage the current stage
     * @return Vbox containing profile buttons
     */
    private VBox createProfileListContent(Stage stage) {
        VBox profileList = new VBox(VBOX_INIT);
        profileList.setAlignment(Pos.CENTER);

        for (int i = 0; i < profileNumbers.size(); i++) {
            int profileNum = profileNumbers.get(i);
            SaveProfile profile = allProfiles.get(i);

            HBox profileRow = new HBox(PROFILE_SPACING);
            profileRow.setAlignment(Pos.CENTER);

            Button profileButton = new Button("Profile "
                    + profileNum + ": " + profile.getPlayerName());
            profileButton.setPrefWidth(PROFILE_WIDTH);

            Button deleteButton = new Button("Delete");

            setupButtonSounds(profileButton);
            setupButtonSounds(deleteButton);

            profileButton.setOnAction(e -> {
                sound.playSound("menu_click");
                selectProfile(stage, profileNum);
            });

            deleteButton.setOnAction(e -> {
                sound.playSound("menu_click");
                deleteProfile(stage, profileNum);
                showProfileSelection(stage);
            });

            profileRow.getChildren().addAll(profileButton, deleteButton);
            profileList.getChildren().add(profileRow);
        }

        return profileList;
    }

    /**
     * Creates a scrollable pane containing the profile list.
     *
     * @param stage the current stage
     * @return scrollpane with profile list
     */
    private ScrollPane createScrollableProfileList(Stage stage) {
        ScrollPane scrollPane = new ScrollPane(createProfileListContent(stage));
        scrollPane.setFitToWidth(true);
        scrollPane.setPadding(new Insets(VBOX_SPACING, 0, 0, 0));
        return scrollPane;
    }

    /**
     * Creates a new profile with the next available number.
     *
     * @param stage the current stage
     */
    private void createNewProfile(Stage stage) {
        int nextProfileNum = 1;
        while (profileNumbers.contains(nextProfileNum)) {
            nextProfileNum++;
        }

        showNameInput(stage, nextProfileNum);
    }

    /**
     * Deletes a profile and all associated save files.
     *
     * @param stage the current stage
     * @param profileNum the profile number to delete
     */
    private void deleteProfile(Stage stage, int profileNum) {
        File saveFile = new File("saves/profile" + profileNum
                + ".txt");
        if (saveFile.exists()) {
            saveFile.delete();
        }

        File savesDir = new File("saves");
        if (savesDir.exists()) {
            File[] saveFiles = savesDir.listFiles((dir, name) ->
                    name.startsWith("profile" + profileNum + "_level")
                            && name.endsWith("_save.txt"));
            if (saveFiles != null) {
                for (File file : saveFiles) {
                    file.delete();
                }
            }
        }

        loadAllProfiles();
    }

    /**
     * Selects a profile and shows level selection or name input.
     *
     * @param stage the current stage
     * @param profileNum the profile number to select
     */
    private void selectProfile(Stage stage, int profileNum) {
        File saveFile = new File("saves/profile" + profileNum
                + ".txt");
        SaveProfile profile = getProfile(profileNum);

        if (!saveFile.exists()) {
            showNameInput(stage, profileNum);
        } else {
            showLevelSelection(stage, profile, profileNum);
        }
    }

    /**
     * Shows the level selection screen for a profile.
     *
     * @param stage the current stage
     * @param profile the selected profile
     * @param profileNum the profile number
     */
    private void showLevelSelection(Stage stage, SaveProfile profile,
                                    int profileNum) {
        VBox root = new VBox(VBOX_INIT);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(VBOX_INSET));

        Text title = new Text(profile.getPlayerName() + " - Select Level");
        title.getStyleClass().add("title-text");
        root.getChildren().add(title);

        Text instruction = new Text("Choose a level to play:");
        instruction.getStyleClass().add("text");
        root.getChildren().add(instruction);

        int lastLevel = profile.getLastLevel();
        for (int i = 1; i <= lastLevel; i++) {
            int levelNum = i;
            File levelFile = new File("levels/Level" + levelNum
                    + ".txt");

            if (levelFile.exists()) {
                String levelKey = "Level" + levelNum;
                int levelScore = profile.getLevelScore(levelKey);

                Button levelButton = new Button("Level " + levelNum
                        + " (High Score: " + levelScore + ")");

                setupButtonSounds(levelButton);

                levelButton.setOnAction(e -> {
                    sound.playSound("menu_click");
                    launchGameAtLevel(stage, profile, profileNum, levelNum);
                });
                root.getChildren().add(levelButton);
            }
        }

        Button backButton = new Button("Back to Profile Selection");
        setupButtonSounds(backButton);

        backButton.setOnAction(e -> {
            sound.playSound("menu_click");
            showProfileSelection(stage);
        });
        root.getChildren().add(backButton);

        Scene scene = new Scene(root, SCENE_WIDTH, SCENE_HEIGHT);
        scene.getStylesheets().add(Objects.requireNonNull(getClass()
                .getResource("/assets/styles/jewelchase.css"))
                .toExternalForm());
        stage.setScene(scene);
    }

    /**
     * Launches a game at a specific level.
     *
     * @param stage the current stage
     * @param profile the selected profile
     * @param profileNum the profile number
     * @param levelNum the level number to play
     */
    private void launchGameAtLevel(Stage stage, SaveProfile profile,
                                   int profileNum, int levelNum) {
        File saveFile = new File("saves/profile" + profileNum
                + "_level" + levelNum + "_save.txt");

        if (saveFile.exists()) {
            showContinueChoice(stage, profile, profileNum, levelNum, saveFile);
        } else {
            startGame(stage, profile, profileNum, levelNum, null);
        }
    }

    /**
     * Shows the continue or start new game choice.
     *
     * @param stage the current stage
     * @param profile the selected profile
     * @param profileNum the profile number
     * @param levelNum the level number
     * @param saveFile the existing save file
     */
    private void showContinueChoice(Stage stage, SaveProfile profile,
                                    int profileNum, int levelNum,
                                    File saveFile) {
        VBox root = new VBox(VBOX_INIT);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(VBOX_INSET));

        Text title = new Text("Continue or Start New?");
        title.getStyleClass().add("title-text");

        Button continueButton = new Button("Continue Saved Game");
        Button newGameButton = new Button("Start New Game");
        Button backButton = new Button("Back");

        setupButtonSounds(continueButton);
        setupButtonSounds(newGameButton);
        setupButtonSounds(backButton);

        continueButton.setOnAction(e -> {
            sound.playSound("menu_click");
            startGame(stage, profile, profileNum, levelNum, saveFile.getPath());
        });

        newGameButton.setOnAction(e -> {
            sound.playSound("menu_click");
            saveFile.delete();
            startGame(stage, profile, profileNum, levelNum, null);
        });

        backButton.setOnAction(e -> {
            sound.playSound("menu_click");
            showLevelSelection(stage, profile, profileNum);
        });

        root.getChildren().addAll(title, continueButton, newGameButton,
                backButton);
        Scene scene = new Scene(root, SCENE_WIDTH, SCENE_HEIGHT);
        scene.getStylesheets().add(Objects.requireNonNull(
                getClass().getResource("/assets/styles/jewelchase.css"))
                .toExternalForm());
        stage.setScene(scene);
    }

    /**
     * Shows the name input screen for a new profile.
     *
     * @param stage the current stage
     * @param profileNum the profile number
     */
    private void showNameInput(Stage stage, int profileNum) {
        VBox root = new VBox(VBOX_INIT);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(VBOX_INSET));

        Text prompt = new Text("Enter Your Name:");
        prompt.getStyleClass().add("title-text");

        TextField nameField = new TextField();
        nameField.setPromptText("Player Name");
        nameField.setMaxWidth(NAME_WIDTH);

        Button confirmButton = new Button("Start Game");
        Button cancelButton = new Button("Cancel");

        setupButtonSounds(confirmButton);
        setupButtonSounds(cancelButton);

        confirmButton.setOnAction(e -> {
            sound.playSound("menu_click");
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                name = "Player" + profileNum;
            }
            SaveProfile profile = new SaveProfile(name, 1);
            saveProfile(profileNum, profile);
            loadAllProfiles();
            launchGame(stage, profile, profileNum);
        });

        cancelButton.setOnAction(e -> {
            sound.playSound("menu_click");
            showProfileSelection(stage);
        });

        root.getChildren().addAll(prompt, nameField,
                confirmButton, cancelButton);

        Scene scene = new Scene(root, SCENE_WIDTH, SCENE_HEIGHT);
        scene.getStylesheets().add(Objects.requireNonNull(
                getClass().getResource("/assets/styles/jewelchase.css"))
                .toExternalForm());
        stage.setScene(scene);
    }

    /**
     * Loads a profile from the file.
     *
     * @param num the profile number
     * @return the loaded profile or default
     */
    public SaveProfile loadProfile(int num) {
        File file = new File("saves/profile" + num + ".txt");

        if (!file.exists()) {
            return new SaveProfile("Player" + num, 1);
        }

        try (Scanner in = new Scanner(file)) {
            String playerName = in.nextLine();
            int lastLevelUnlocked = Integer.parseInt(in.nextLine());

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
     * Saves a profile to file.
     *
     * @param num the profile number
     * @param profile the profile to save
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
        } catch (Exception ignored) {

        }
    }

    /**
     * Shows the high score menu.
     *
     * @param stage the current stage
     */
    private void showHighScoreMenu(Stage stage) {
        VBox root = new VBox(VBOX_INIT);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(VBOX_INSET));

        Text title = new Text("High Score Board");
        title.getStyleClass().add("title-text");
        root.getChildren().add(title);

        Text instruction = new Text("Select a level to view:");
        instruction.getStyleClass().add("text");
        root.getChildren().add(instruction);

        for (int i = 1; i <= LEVELS; i++) {
            int levelNum = i;
            File levelFile = new File("levels/Level" + levelNum
                    + ".txt");

            if (levelFile.exists()) {
                Button levelButton = new Button("Level " + levelNum);
                setupButtonSounds(levelButton);

                levelButton.setOnAction(e -> {
                    sound.playSound("menu_click");
                    showHighScoresForLevel(stage, levelNum);
                });
                root.getChildren().add(levelButton);
            }
        }

        Button backButton = new Button("Back to Main Menu");
        setupButtonSounds(backButton);

        backButton.setOnAction(e -> {
            sound.playSound("menu_click");
            start(stage);
        });
        root.getChildren().add(backButton);

        Scene scene = new Scene(root, SCENE_WIDTH, SCENE_HEIGHT);
        scene.getStylesheets().add(Objects.requireNonNull(
                getClass().getResource("/assets/styles/jewelchase.css"))
                .toExternalForm());
        stage.setScene(scene);
    }

    /**
     * Show high scores for specific level.
     *
     * @param stage the current stage
     * @param levelNum the levels number
     */
    private void showHighScoresForLevel(Stage stage, int levelNum) {
        VBox root = new VBox(VBOX_INIT);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(VBOX_INSET));

        Text title = new Text("Level " + levelNum + " - High Scores");
        title.getStyleClass().add("title-text");
        root.getChildren().add(title);

        HighScoreTable highScoreTable =
                new HighScoreTable(levelNum, allProfiles);
        List<SaveProfile> topProfiles = highScoreTable.getTopProfiles();
        String levelKey = "Level" + levelNum;

        if (topProfiles.isEmpty()) {
            Text noScores = new Text("No scores yet!");
            noScores.getStyleClass().add("text");
            root.getChildren().add(noScores);
        } else {
            for (int i = 0; i < topProfiles.size(); i++) {
                SaveProfile profile = topProfiles.get(i);
                Text scoreText = new Text((i + 1)
                        + ". " + profile.getPlayerName()
                        + " - " + profile.getLevelScore(levelKey));
                scoreText.getStyleClass().add("text");
                root.getChildren().add(scoreText);
            }
        }

        Button backButton = new Button("Back");
        setupButtonSounds(backButton);

        backButton.setOnAction(e -> {
            sound.playSound("menu_click");
            showHighScoreMenu(stage);
        });
        root.getChildren().add(backButton);

        Scene scene = new Scene(root, SCENE_WIDTH, SCENE_HEIGHT);
        scene.getStylesheets().add(Objects.requireNonNull(
                getClass().getResource("/assets/styles/jewelchase.css"))
                .toExternalForm());
        stage.setScene(scene);
    }

    /**
     * Starts a new game instance.
     *
     * @param stage the current stage
     * @param profile the players profile
     * @param profileNum the profile number
     * @param levelNum the level number
     * @param saveFilePath the path to save the file
     */
    private void startGame(Stage stage, SaveProfile profile, int profileNum,
                           int levelNum, String saveFilePath) {
        try {
            Game game = new Game(stage, profile, profileNum, this,
                    levelNum);
            game.setSaveFilePath(saveFilePath);
            game.start();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    /**
     * Launches the game with a profile.
     *
     * @param stage the current stage
     * @param profile the player profile
     * @param profileNum the profile number
     */
    private void launchGame(Stage stage, SaveProfile profile, int profileNum) {
        try {
            Game game = new Game(stage, profile, profileNum, this,
                    profile.getLastLevel());
            game.start();
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Starts the Jewel Chase game application.
     * Calls the JavaFX framework to initialize and run the game.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        launch();
    }
}

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

/**
 * The class sets out a stage of the game using a 2D tile array and handles the win conditions
 * and score of the level.
 */
public class Level {
    private int score;
    private int timeRemaining;
    private int totalItems;
    private int collectedItems;
    private Tile[][] board;

    public Level(Tile[][] board, int score, int timeRemaining, int totalItems) {
        this.board = board;
        this.score = score;
        this.timeRemaining = timeRemaining;
        this.totalItems = totalItems;
        this.collectedItems = 0;
    }

    //TEST DEFAULT CONSTRUCTOR (KEEP FOR NOW!!!)
    public Level() {
        board = new Tile[8][12]; // height 8, width 12 for example

        for (int y = 0; y < board.length; y++) {
            for (int x = 0; x < board[y].length; x++) {

                // Example tile colours (4 colours per tile)
                Colour[] colours = {
                        Colour.GREEN,
                        Colour.RED,
                        Colour.RED,
                        Colour.GREEN
                };

                board[y][x] = new Tile(x, y, null, colours);
            }
        }
    }

    /**
     * Constructor to read the tiles from a file
     * @param filePath Name of file in directory
     * @throws FileNotFoundException Incase file is not found
     */
    public Level(String filePath) throws FileNotFoundException {
        Scanner in = new Scanner(new File(filePath));

        // Read width and height for board
        int width = in.nextInt();
        int height = in.nextInt();
        in.nextLine();

        // Max boundaries for board
        board = new Tile[height][width];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                String tileToken = in.next();
                char[] tileChars = tileToken.toCharArray();
                Colour[] colours = new Colour[4];
                for (int i = 0; i < 4; i++) {
                    colours[i] = charToColour(tileChars[i]);
                }
                board[y][x] = new Tile(x, y, null, colours);
            }
        }

        in.close();
    }

    /**
     * Helper method to make a character into our Colour enum to be painted on canvas
     * @param c character of colour
     * @return Enum colour
     */
    private Colour charToColour(char c) {
        switch (c) {
            case 'R':
                return Colour.RED;
            case 'G':
                return Colour.GREEN;
            case 'Y':
                return Colour.YELLOW;
            case 'B':
                return Colour.BLUE;
            case 'C':
                return Colour.CYAN;
            case 'M':
                return Colour.MAGENTA;
            default:
                return null;
        }
    }


    public Tile[][] getBoard() {
        return board;
    }
}

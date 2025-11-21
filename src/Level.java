import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * The class sets out a stage of the game using a 2D tile array and handles the win conditions
 * and score of the level.
 */
public class Level {
    private int score;
    private int timeRemaining;
    private Tile[][] board;
    private FlyingAssassin flyingAssassin;
    private FloorFollowingThief floorFollower;
    private SmartThief smartThief;

    /**
     * Constructor to read the tiles from a file
     *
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
                board[y][x] = new Tile(null, colours);
            }
        }
        while (in.hasNext()) {
            String entityToken = in.next();
            int x = in.nextInt();
            int y = in.nextInt();
            String directionToken = in.next();
            Direction direction = Direction.valueOf(directionToken);

            switch (entityToken) {
                case "FlyingAssassin":
                    flyingAssassin = new FlyingAssassin(x, y, direction);
                    break;
                case "FloorFollowingThief":
                    String colourToken = in.next();
                    Colour colour = Colour.valueOf(colourToken);
                    floorFollower = new FloorFollowingThief(x, y, direction, colour);
                    break;
                case "SmartThief":
                    smartThief = new SmartThief(x, y, direction);
                    break;
            }


        }
        in.close();
    }

    /**
     * Helper method to make a character into our Colour enum to be painted on canvas
     *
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

    /**
     * Check if a move from one position to another is valid
     * Searches for the first tile in the given direction that shares a color with the current tile
     * Wraps around edges if necessary
     *
     * @param current    Current position
     * @param directionX Direction x (-1 for left, 1 for right, 0 for vertical)
     * @param directionY Direction y (-1 for up, 1 for down, 0 for horizontal)
     * @return Coord of the next valid position, or null if none found
     */
    public Coord isValidMove(Coord current, int directionX, int directionY) {
        Tile currentTile = board[current.getY()][current.getX()];
        Colour[] currentColours = currentTile.getColours();

        return searchForMatchingTile(current, directionX, directionY, currentColours);
    }

    /**
     * Search for the next tile in a direction that shares a color with the given colors
     *
     * @param current       current position
     * @param directionX    Direction x (-1 for left and +1 for right)
     * @param directionY    Direction y (-1 for up and +1 for down)
     * @param targetColours Colors to match with
     * @return Coord of the next valid position, or null if none found
     */
    private Coord searchForMatchingTile(Coord current, int directionX, int directionY, Colour[] targetColours) {
        int boardWidth = board[0].length;
        int boardHeight = board.length;

        int targetX = current.getX();
        int targetY = current.getY();

        // Search until we loop back to starting position
        do {
            // Move to next tile
            targetX += directionX;
            targetY += directionY;

            // Wrap around by adding width and height to our target cords, to ensure that modulo will be positive
            targetX = (targetX + boardWidth) % boardWidth;
            targetY = (targetY + boardHeight) % boardHeight;

            // check if the target tile shares a common colour before finally moving
            if (board[targetY][targetX].hasCommonColour(targetColours)) {
                return new Coord(targetX, targetY);
            }
        } while (!(targetX == current.getX() && targetY == current.getY()));
        return null;
    }

    public Tile[][] getBoard() {
        return board;
    }

    public int getWidth() {
        return board[0].length;
    }

    public int getHeight() {
        return board.length;
    }

    public FlyingAssassin getFlyingAssassin() {
        return flyingAssassin;
    }
    public FloorFollowingThief getFloorFollowingThief() {
        return floorFollower;
    }
}

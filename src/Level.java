/**
 * The class sets out a stage of the game using a 2D tile array and handles the win conditions
 *  and score of the level.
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

    public Tile[][] getBoard() { return board; }
}

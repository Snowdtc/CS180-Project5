/**
 * GameLogic class
 * Stores the maze layout as a 2D integer array.
 * 1 represents a wall, 0 represents an empty path.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
public class GameLogic {

    // Wall and path constants
    public static final int WALL = 1;
    public static final int PATH = 0;

    // Maze dimensions
    public static final int ROWS = 15;
    public static final int COLS = 20;

    // Tile size in pixels (800/20 = 40, 600/15 = 40)
    public static final int TILE_SIZE = 40;

    // Start position (top-left area)
    public static final int START_ROW = 1;
    public static final int START_COL = 1;

    // Exit position (bottom-right area)
    public static final int EXIT_ROW = 13;
    public static final int EXIT_COL = 18;

    // The maze grid
    private int[][] maze;

    // Current player position (row and column)
    private int playerRow;
    private int playerCol;

    // Constructor builds the maze
    public GameLogic() {
        // Place the player at the start
        playerRow = START_ROW;
        playerCol = START_COL;
        maze = new int[][] {
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
            {1, 0, 0, 0, 1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 1, 0, 0, 0, 0, 1},
            {1, 0, 1, 0, 1, 0, 1, 1, 1, 0, 1, 0, 1, 0, 1, 0, 1, 1, 0, 1},
            {1, 0, 1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 1},
            {1, 0, 1, 1, 1, 1, 1, 0, 1, 1, 1, 1, 1, 1, 1, 1, 0, 1, 0, 1},
            {1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1, 0, 1},
            {1, 1, 1, 1, 1, 0, 1, 1, 1, 1, 1, 0, 1, 1, 0, 1, 0, 1, 0, 1},
            {1, 0, 0, 0, 1, 0, 0, 0, 0, 0, 1, 0, 1, 0, 0, 0, 0, 1, 0, 1},
            {1, 0, 1, 0, 1, 1, 1, 1, 1, 0, 1, 0, 1, 0, 1, 1, 1, 1, 0, 1},
            {1, 0, 1, 0, 0, 0, 0, 0, 1, 0, 1, 0, 0, 0, 1, 0, 0, 0, 0, 1},
            {1, 0, 1, 1, 1, 1, 1, 0, 1, 0, 1, 1, 1, 1, 1, 0, 1, 1, 0, 1},
            {1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 1},
            {1, 1, 1, 1, 1, 0, 1, 1, 1, 0, 1, 1, 1, 1, 1, 1, 1, 0, 1, 1},
            {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}
        };
    }

    // Returns the tile value at the given row and column
    public int getTile(int row, int col) {
        return maze[row][col];
    }

    // Returns the number of rows in the maze
    public int getRows() {
        return ROWS;
    }

    // Returns the number of columns in the maze
    public int getCols() {
        return COLS;
    }

    // Returns the tile size in pixels
    public int getTileSize() {
        return TILE_SIZE;
    }

    // Returns the player's current row
    public int getPlayerRow() {
        return playerRow;
    }

    // Returns the player's current column
    public int getPlayerCol() {
        return playerCol;
    }

    /*
     * Moves the player by one tile in the given direction.
     * dRow and dCol are the row/column changes (for example, -1, 0, or 1).
     * The move is ignored if it would hit a wall or leave the maze.
     */
    public void movePlayer(int dRow, int dCol) {
        int newRow = playerRow + dRow;
        int newCol = playerCol + dCol;

        // Check the new position is inside the maze and not a wall
        if (newRow >= 0 && newRow < ROWS && newCol >= 0 && newCol < COLS) {
            if (maze[newRow][newCol] == PATH) {
                playerRow = newRow;
                playerCol = newCol;
            }
        }
    }
}

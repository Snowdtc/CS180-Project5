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

    // Constructor builds the maze
    public GameLogic() {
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
}

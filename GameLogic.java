/**
 * GameLogic class
 * Stores the maze layout as a 2D integer array.
 * 1 represents a wall, 0 represents an empty path.
 * Also stores the player position, the coins, the key, the exit door,
 * the score and the win condition.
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

    // Points added for each coin collected
    public static final int COIN_POINTS = 10;

    // The maze grid
    private int[][] maze;

    // Current player position (row and column)
    private int playerRow;
    private int playerCol;

    // Coins: parallel arrays holding the row, column and whether it is active
    private int[] coinRows;
    private int[] coinCols;
    private boolean[] coinActive;

    // The single key and whether it has been collected
    private int keyRow;
    private int keyCol;
    private boolean keyCollected;

    // The player's current score
    private int score;

    // Becomes true once the player reaches the exit while holding the key
    private boolean levelComplete;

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

        // Place five coins on reachable path tiles (not the start, exit or key)
        coinRows = new int[] {1, 3, 7, 9, 11};
        coinCols = new int[] {5, 4, 7, 5, 8};
        coinActive = new boolean[] {true, true, true, true, true};

        // Place the key on a reachable path tile
        keyRow = 5;
        keyCol = 9;
        keyCollected = false;

        // Start with a score of zero and the level unfinished
        score = 0;
        levelComplete = false;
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

    // Returns the exit row (where the door is drawn)
    public int getExitRow() {
        return EXIT_ROW;
    }

    // Returns the exit column (where the door is drawn)
    public int getExitCol() {
        return EXIT_COL;
    }

    // Returns how many coins are placed in total
    public int getCoinCount() {
        return coinRows.length;
    }

    // Returns the row of the coin at index i
    public int getCoinRow(int i) {
        return coinRows[i];
    }

    // Returns the column of the coin at index i
    public int getCoinCol(int i) {
        return coinCols[i];
    }

    // Returns true if the coin at index i is still on the board
    public boolean isCoinActive(int i) {
        return coinActive[i];
    }

    // Returns the row of the key
    public int getKeyRow() {
        return keyRow;
    }

    // Returns the column of the key
    public int getKeyCol() {
        return keyCol;
    }

    // Returns true if the key has been collected
    public boolean isKeyCollected() {
        return keyCollected;
    }

    // Returns the current score
    public int getScore() {
        return score;
    }

    // Returns true once the player finishes the level at the exit
    public boolean isLevelComplete() {
        return levelComplete;
    }

    /*
     * Moves the player by one tile in the given direction.
     * dRow and dCol are the row/column changes (for example, -1, 0, or 1).
     * The move is ignored if it would hit a wall or leave the maze.
     * After a successful move, this checks for coins, the key and the exit.
     */
    public void movePlayer(int dRow, int dCol) {
        // If the level is already finished, do not move anymore
        if (levelComplete) {
            return;
        }

        int newRow = playerRow + dRow;
        int newCol = playerCol + dCol;

        // Check the new position is inside the maze and not a wall
        if (newRow >= 0 && newRow < ROWS && newCol >= 0 && newCol < COLS) {
            if (maze[newRow][newCol] == PATH) {
                playerRow = newRow;
                playerCol = newCol;
                checkPickups();
                checkExit();
            }
        }
    }

    /*
     * Checks whether the player is standing on a coin or the key and
     * collects it, updating the score as needed.
     */
    private void checkPickups() {
        // Loop over every coin and collect the one on the player's tile
        for (int i = 0; i < coinRows.length; i++) {
            if (coinActive[i] && coinRows[i] == playerRow && coinCols[i] == playerCol) {
                coinActive[i] = false;
                score = score + COIN_POINTS;
            }
        }

        // Collect the key if the player is standing on it
        if (!keyCollected && keyRow == playerRow && keyCol == playerCol) {
            keyCollected = true;
        }
    }

    /*
     * Checks whether the player reached the exit. The level is only
     * completed if the key has already been collected.
     */
    private void checkExit() {
        if (playerRow == EXIT_ROW && playerCol == EXIT_COL && keyCollected) {
            levelComplete = true;
        }
    }
}

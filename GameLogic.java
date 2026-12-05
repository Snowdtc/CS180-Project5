/**
 * GameLogic class
 * Stores the maze layout as a 2D integer array.
 * 1 represents a wall, 0 represents an empty path.
 * Also stores the player position, the coins, the key, the exit door,
 * the two enemies (a patrolling slime and a chasing ghost), the score,
 * the lives and the win / game-over conditions.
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

    // Number of lives the player starts with
    public static final int START_LIVES = 3;

    // Number of animation frames in the slime sprite sheet
    public static final int SLIME_FRAME_COUNT = 3;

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

    // How many lives the player has left
    private int lives;

    // Becomes true when the player runs out of lives
    private boolean gameOver;

    // Counts successful player moves so the ghost only moves every second one
    private int moveCount;

    // Slime: patrols back and forth along one open row (a horizontal corridor)
    private int slimeStartRow;
    private int slimeStartCol;
    private int slimeRow;
    private int slimeCol;
    private int slimeDir;          // +1 = move right, -1 = move left
    private int slimeFrame;        // which animation frame to show (0,1,2)

    // Ghost: chases the player one tile at a time
    private int ghostStartRow;
    private int ghostStartCol;
    private int ghostRow;
    private int ghostCol;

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

        // Start with full lives and the game running
        lives = START_LIVES;
        gameOver = false;
        moveCount = 0;

        // The slime patrols back and forth along an open corridor on row 11
        // (clear tiles between the walls at column 6 and column 16).
        slimeStartRow = 11;
        slimeStartCol = 8;
        slimeRow = slimeStartRow;
        slimeCol = slimeStartCol;
        slimeDir = 1;
        slimeFrame = 0;

        // The ghost starts in an open middle area and chases the player
        ghostStartRow = 7;
        ghostStartCol = 9;
        ghostRow = ghostStartRow;
        ghostCol = ghostStartCol;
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

    // Returns the number of lives the player has left
    public int getLives() {
        return lives;
    }

    // Returns true when the player has run out of lives
    public boolean isGameOver() {
        return gameOver;
    }

    // Returns the slime's current row
    public int getSlimeRow() {
        return slimeRow;
    }

    // Returns the slime's current column
    public int getSlimeCol() {
        return slimeCol;
    }

    // Returns the slime's current animation frame (0, 1 or 2)
    public int getSlimeFrame() {
        return slimeFrame;
    }

    // Returns the ghost's current row
    public int getGhostRow() {
        return ghostRow;
    }

    // Returns the ghost's current column
    public int getGhostCol() {
        return ghostCol;
    }

    /*
     * Moves the player by one tile in the given direction.
     * dRow and dCol are the row/column changes (for example, -1, 0, or 1).
     * The move is ignored if it would hit a wall or leave the maze, and it is
     * also ignored once the level is finished or the game is over.
     * Because the game is turn-based, the enemies only take their turn after
     * the player has made a successful move.
     */
    public void movePlayer(int dRow, int dCol) {
        // Once the level is won or the game is over, nothing can move
        if (levelComplete || gameOver) {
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

                // If the player just finished the level, stop right here
                if (levelComplete) {
                    return;
                }

                // If the player walked onto an enemy, that is a hit
                if (collides()) {
                    handleHit();
                    return;
                }

                // Enemies take their turn after a successful player move
                slimeMove();
                moveCount = moveCount + 1;
                if (moveCount % 2 == 0) {
                    ghostMove();
                }

                // If an enemy moved onto the player, that is also a hit
                if (collides()) {
                    handleHit();
                }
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

    /*
     * Moves the slime one tile along its patrol row. If the next tile in the
     * current direction is a wall (or the edge of the maze), it reverses
     * direction instead of moving.
     */
    private void slimeMove() {
        int nextCol = slimeCol + slimeDir;

        // See if the tile ahead is a clear path
        if (nextCol >= 0 && nextCol < COLS && maze[slimeRow][nextCol] == PATH) {
            slimeCol = nextCol;
            // Advance the walking animation each time the slime actually moves
            slimeFrame = (slimeFrame + 1) % SLIME_FRAME_COUNT;
        } else {
            // Hit a wall, so turn around and face the other way
            slimeDir = -slimeDir;
        }
    }

    /*
     * Moves the ghost one tile toward the player. It tries the direction that
     * closes the bigger gap first, then falls back to the other axis, and it
     * never walks through a wall. If both ways are blocked it stays put.
     */
    private void ghostMove() {
        int rowGap = playerRow - ghostRow;
        int colGap = playerCol - ghostCol;

        // Turn the gaps into single-step directions (-1, 0 or +1)
        int vertStep = 0;
        if (rowGap > 0) {
            vertStep = 1;
        } else if (rowGap < 0) {
            vertStep = -1;
        }
        int horizStep = 0;
        if (colGap > 0) {
            horizStep = 1;
        } else if (colGap < 0) {
            horizStep = -1;
        }

        int absRow = Math.abs(rowGap);
        int absCol = Math.abs(colGap);

        if (absRow >= absCol) {
            // Prefer the vertical step because the row gap is bigger
            if (canMove(ghostRow + vertStep, ghostCol)) {
                ghostRow = ghostRow + vertStep;
            } else if (canMove(ghostRow, ghostCol + horizStep)) {
                ghostCol = ghostCol + horizStep;
            }
        } else {
            // Prefer the horizontal step because the column gap is bigger
            if (canMove(ghostRow, ghostCol + horizStep)) {
                ghostCol = ghostCol + horizStep;
            } else if (canMove(ghostRow + vertStep, ghostCol)) {
                ghostRow = ghostRow + vertStep;
            }
        }
    }

    // Returns true if the given tile is inside the maze and is a clear path
    private boolean canMove(int row, int col) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) {
            return false;
        }
        return maze[row][col] == PATH;
    }

    // Returns true if the player shares a tile with either enemy
    private boolean collides() {
        boolean hitSlime = (playerRow == slimeRow && playerCol == slimeCol);
        boolean hitGhost = (playerRow == ghostRow && playerCol == ghostCol);
        return hitSlime || hitGhost;
    }

    /*
     * Handles a collision: takes away one life and either ends the game (when
     * lives reach zero) or sends the player and the enemies back to their
     * starting spots while keeping the coins, key and score.
     */
    private void handleHit() {
        lives = lives - 1;

        if (lives <= 0) {
            lives = 0;
            gameOver = true;
        } else {
            resetPositions();
        }
    }

    /*
     * Puts the player and both enemies back at their starting tiles. Collected
     * items, the score and the level state are intentionally left unchanged.
     */
    private void resetPositions() {
        playerRow = START_ROW;
        playerCol = START_COL;

        slimeRow = slimeStartRow;
        slimeCol = slimeStartCol;
        slimeDir = 1;
        slimeFrame = 0;

        ghostRow = ghostStartRow;
        ghostCol = ghostStartCol;
    }
}

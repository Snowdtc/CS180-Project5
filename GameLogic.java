import java.util.Stack;

/**
 * GameLogic class
 * Stores the maze layouts as 2D integer arrays (one per level).
 * 1 represents a wall, 0 represents an empty path.
 * Also stores the player position, the coins, the key, the exit door,
 * the two enemies (a patrolling slime and a chasing ghost), the score,
 * the lives, the current level and the win / game-over conditions.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
public class GameLogic {

    // Wall and path constants
    public static final int WALL = 1;
    public static final int PATH = 0;

    // Maze dimensions (the same for every level)
    public static final int ROWS = 15;
    public static final int COLS = 20;

    // Tile size in pixels (800/20 = 40, 600/15 = 40)
    public static final int TILE_SIZE = 40;

    // Start position (top-left area, used by every level)
    public static final int START_ROW = 1;
    public static final int START_COL = 1;

    // Points added for each coin collected
    public static final int COIN_POINTS = 10;

    // Number of lives the player starts with
    public static final int START_LIVES = 3;

    // Number of animation frames in the slime sprite sheet
    public static final int SLIME_FRAME_COUNT = 3;

    // Number of playable levels
    public static final int NUM_LEVELS = 3;

    // Number of coins per level
    private static final int COINS_PER_LEVEL = 5;

    // The three maze grids: mazes[level][row][col]
    private int[][][] mazes;

    // The level the player is on right now (0, 1 or 2)
    private int currentLevel;

    // The active maze (a reference to mazes[currentLevel])
    private int[][] maze;

    // Current player position (row and column)
    private int playerRow;
    private int playerCol;

    // Coins: parallel arrays holding the row, column and whether it is active
    private int[] coinRows;
    private int[] coinCols;
    private boolean[] coinActive;

    // Where the coins go on each level (coinsRowsByLevel[level][i])
    private int[][] coinRowsByLevel;
    private int[][] coinColsByLevel;

    // The single key for the current level and whether it is collected
    private int keyRow;
    private int keyCol;
    private boolean keyCollected;

    // Where the key goes on each level
    private int[] keyRowByLevel;
    private int[] keyColByLevel;

    // The exit door for the current level
    private int exitRow;
    private int exitCol;

    // Where the exit goes on each level
    private int[] exitRowByLevel;
    private int[] exitColByLevel;

    // The player's current score (kept between levels)
    private int score;

    // Becomes true once the player finishes the last level
    private boolean gameWon;

    // How many lives the player has left (kept between levels)
    private int lives;

    // Becomes true when the player runs out of lives
    private boolean gameOver;

    // Stays false until the player presses ENTER on the title screen. While it
    // is false no movement or level skipping is allowed.
    private boolean started;

    // Counts successful player moves so the ghost can move on a schedule
    private int moveCount;

    // Slime: patrols back and forth along one open row (a horizontal corridor)
    private int slimeRow;
    private int slimeCol;
    private int slimeDir;          // +1 = move right, -1 = move left
    private int slimeFrame;        // which animation frame to show (0,1,2)

    // Where the slime patrols on each level (row and starting column)
    private int[] slimeRowByLevel;
    private int[] slimeColByLevel;

    // Ghost: chases the player one tile at a time
    private int ghostRow;
    private int ghostCol;

    // Where the ghost starts on each level
    private int[] ghostRowByLevel;
    private int[] ghostColByLevel;

    // Undo history: a snapshot of the game is pushed before every successful
    // player move. Restoring is not implemented yet; for now the stack only
    // stores states. It is cleared whenever the level changes.
    private Stack<GameState> undoStack;

    // Constructor builds the mazes and starts the first level
    public GameLogic() {
        buildMazes();
        undoStack = new Stack<GameState>();

        // Where the coins, key and exit go on each level
        coinRowsByLevel = new int[][] {
            {1, 3, 7, 9, 11},     // level 1
            {1, 3, 5, 9, 11},     // level 2
            {1, 3, 7, 9, 13}      // level 3
        };
        coinColsByLevel = new int[][] {
            {5, 4, 7, 5, 8},      // level 1
            {3, 3, 5, 5, 5},      // level 2
            {2, 1, 2, 7, 12}      // level 3
        };
        keyRowByLevel = new int[] {5, 5, 9};
        keyColByLevel = new int[] {9, 10, 13};
        exitRowByLevel = new int[] {13, 13, 13};
        exitColByLevel = new int[] {18, 18, 18};

        // Slime patrol rows and starting columns (open corridors).
        // On level 2 the slime starts in the short right-hand stub of row 11
        // (columns 13-16) instead of the long middle corridor, so that the
        // middle corridor is not a forced-collision gate and the level stays
        // realistically completable while still dodging the slime.
        slimeRowByLevel = new int[] {11, 11, 7};
        slimeColByLevel = new int[] {8, 13, 12};

        // Ghost starting tiles
        ghostRowByLevel = new int[] {7, 5, 5};
        ghostColByLevel = new int[] {9, 1, 9};

        // Start with full lives, zero score and the first level, but stay on
        // the title screen until the player presses ENTER.
        score = 0;
        lives = START_LIVES;
        gameWon = false;
        gameOver = false;
        started = false;

        // Put the player, coins, key, exit and enemies for level 1
        loadLevel(0);
    }

    // Returns true once the player has left the title screen and is playing
    public boolean isStarted() {
        return started;
    }

    // Leaves the title screen and begins play. Does nothing during a run.
    public void startGame() {
        started = true;
    }

    /*
     * Restarts the whole game from the beginning. It resets the score, lives,
     * level, coins, key, enemy and player positions, the movement counter and
     * the win / game-over conditions, then drops straight back into play.
     */
    public void restart() {
        score = 0;
        lives = START_LIVES;
        gameWon = false;
        gameOver = false;
        loadLevel(0);
        started = true;
    }

    /*
     * Creates the three maze grids. Level 1 is the original maze; levels 2 and
     * 3 add more walls so the game gets harder.
     */
    private void buildMazes() {
        mazes = new int[NUM_LEVELS][][];

        // Level 1 (the original maze)
        mazes[0] = new int[][] {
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

        // Level 2 (more walls, more winding paths)
        mazes[1] = new int[][] {
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
            {1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 1},
            {1, 0, 1, 1, 1, 0, 1, 0, 1, 1, 1, 0, 1, 0, 1, 1, 1, 1, 0, 1},
            {1, 0, 1, 0, 0, 0, 1, 0, 0, 0, 1, 0, 1, 0, 0, 0, 0, 1, 0, 1},
            {1, 0, 1, 0, 1, 1, 1, 1, 1, 0, 1, 1, 1, 1, 1, 1, 0, 1, 0, 1},
            {1, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 1},
            {1, 1, 1, 0, 1, 0, 1, 1, 1, 1, 1, 1, 1, 1, 0, 1, 1, 1, 1, 1},
            {1, 0, 0, 0, 1, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 1},
            {1, 0, 1, 1, 1, 1, 1, 0, 1, 0, 1, 1, 0, 1, 1, 1, 1, 1, 0, 1},
            {1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 1, 0, 1},
            {1, 1, 1, 1, 1, 0, 1, 1, 1, 1, 1, 0, 1, 1, 1, 1, 0, 1, 0, 1},
            {1, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 1},
            {1, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 1, 0, 1, 1, 1, 1, 0, 1},
            {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 1, 0, 0, 0, 0, 1},
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}
        };

        // Level 3 (the hardest maze, tightest paths)
        mazes[2] = new int[][] {
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
            {1, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1},
            {1, 0, 1, 1, 1, 0, 1, 0, 1, 0, 1, 1, 1, 0, 1, 0, 1, 1, 0, 1},
            {1, 0, 0, 0, 1, 0, 1, 0, 0, 0, 1, 0, 0, 0, 0, 0, 1, 0, 0, 1},
            {1, 0, 1, 0, 1, 0, 1, 1, 1, 1, 1, 0, 1, 1, 1, 1, 1, 0, 1, 1},
            {1, 0, 1, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1},
            {1, 0, 1, 1, 1, 1, 1, 1, 1, 0, 1, 1, 1, 1, 1, 1, 1, 0, 1, 1},
            {1, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 1},
            {1, 1, 1, 1, 1, 1, 1, 0, 1, 1, 1, 1, 1, 1, 1, 0, 1, 0, 1, 1},
            {1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 1, 1},
            {1, 0, 1, 1, 1, 0, 1, 0, 1, 1, 1, 1, 1, 0, 1, 1, 1, 0, 1, 1},
            {1, 0, 1, 0, 0, 0, 1, 0, 1, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 1},
            {1, 0, 1, 0, 1, 1, 1, 0, 1, 0, 1, 1, 1, 1, 1, 0, 1, 1, 0, 1},
            {1, 0, 0, 0, 1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1},
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}
        };
    }

    /*
     * Loads a level by index. It sets the maze and the positions of the coins,
     * key, exit and enemies, and resets the player and enemies to their start.
     * The score and the lives are intentionally left unchanged so they carry
     * over from one level to the next.
     */
    private void loadLevel(int level) {
        // Undo only works within one level, so clear the history whenever the
        // level changes (this also covers skipping, advancing and restarting).
        undoStack.clear();

        currentLevel = level;
        maze = mazes[level];

        // Copy this level's coin, key and exit spots into the live arrays
        coinRows = new int[COINS_PER_LEVEL];
        coinCols = new int[COINS_PER_LEVEL];
        coinActive = new boolean[COINS_PER_LEVEL];
        for (int i = 0; i < COINS_PER_LEVEL; i++) {
            coinRows[i] = coinRowsByLevel[level][i];
            coinCols[i] = coinColsByLevel[level][i];
            coinActive[i] = true;
        }

        keyRow = keyRowByLevel[level];
        keyCol = keyColByLevel[level];
        keyCollected = false;

        exitRow = exitRowByLevel[level];
        exitCol = exitColByLevel[level];

        // Put the player and both enemies at this level's start spots
        moveCount = 0;
        resetPositions();
    }

    // Returns the maze grid for the current level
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

    // Returns the current level number for display (1, 2 or 3)
    public int getLevel() {
        return currentLevel + 1;
    }

    // Returns the total number of levels
    public int getLevelCount() {
        return NUM_LEVELS;
    }

    // Returns the exit row (where the door is drawn)
    public int getExitRow() {
        return exitRow;
    }

    // Returns the exit column (where the door is drawn)
    public int getExitCol() {
        return exitCol;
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

    // Returns true once the player finishes the last level
    public boolean isGameWon() {
        return gameWon;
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
     * Returns how many player moves pass before the slime moves. It is every
     * third move on levels 1 and 2, and every second move on level 3 (harder).
     */
    private int getSlimeEvery() {
        if (currentLevel == NUM_LEVELS - 1) {
            return 2;
        }
        return 3;
    }

    /*
     * Returns how many player moves pass before the ghost moves. It is every
     * fourth move on level 1, every third move on level 2, and every second
     * move on level 3 (harder each level).
     */
    private int getGhostEvery() {
        if (currentLevel == 0) {
            return 4;
        } else if (currentLevel == 1) {
            return 3;
        }
        return 2;
    }

    /*
     * Pushes a snapshot of the current game onto the undo stack. It copies the
     * coin-active flags so the saved state does not share the live array.
     */
    private void saveState() {
        GameState state = new GameState(
                playerRow, playerCol,
                slimeRow, slimeCol, slimeDir, slimeFrame,
                ghostRow, ghostCol,
                score, lives,
                coinActive, keyCollected,
                moveCount, currentLevel,
                gameOver, gameWon);
        undoStack.push(state);
    }

    // Returns how many states are stored on the undo stack (for testing and
    // for showing in the status bar)
    public int getUndoCount() {
        return undoStack.size();
    }

    /*
     * Rolls the game back one turn. If any saved states exist, the most
     * recent one is popped and every field that changes during a turn is
     * restored from it. Undoing never pushes a new state. After winning,
     * undo is disabled so the win cannot be undone.
     */
    public void undo() {
        // Do not allow undoing after the game has been won.
        if (gameWon) {
            return;
        }
        // Nothing to roll back if the stack is empty.
        if (undoStack.isEmpty()) {
            return;
        }

        // Take the most recent snapshot off the stack.
        GameState state = undoStack.pop();

        // Restore every field that was saved with the snapshot.
        playerRow = state.getPlayerRow();
        playerCol = state.getPlayerCol();
        slimeRow = state.getSlimeRow();
        slimeCol = state.getSlimeCol();
        slimeDir = state.getSlimeDir();
        slimeFrame = state.getSlimeFrame();
        ghostRow = state.getGhostRow();
        ghostCol = state.getGhostCol();
        score = state.getScore();
        lives = state.getLives();
        keyCollected = state.isKeyCollected();
        moveCount = state.getMoveCount();
        gameOver = state.isGameOver();
        gameWon = state.isGameWon();

        // The getter returns a fresh copy, so it is safe to assign directly
        // (the live array and the snapshot do not share a reference).
        coinActive = state.getCoinActive();

        // If the level reference somehow differed, keep it in sync with the
        // maze and exit/key/coin placement arrays for that level.
        currentLevel = state.getCurrentLevel();
        maze = mazes[currentLevel];
    }

    /*
     * Moves the player by one tile in the given direction.
     * dRow and dCol are the row/column changes (for example, -1, 0, or 1).
     * The move is ignored if it would hit a wall or leave the maze, and it is
     * also ignored once the game is won or over. Because the game is turn-based,
     * the enemies only take their turn after a successful player move.
     */
    public void movePlayer(int dRow, int dCol) {
        // Before the game starts, or once it is won or over, nothing can move
        if (!started || gameWon || gameOver) {
            return;
        }

        int newRow = playerRow + dRow;
        int newCol = playerCol + dCol;

        // Check the new position is inside the maze and not a wall
        if (newRow >= 0 && newRow < ROWS && newCol >= 0 && newCol < COLS) {
            if (maze[newRow][newCol] == PATH) {
                // The move is valid, so save the current state for undo before
                // anything changes. Blocked (wall/out-of-bounds) moves save nothing.
                saveState();

                playerRow = newRow;
                playerCol = newCol;
                checkPickups();

                // If reaching the exit finished or advanced the level, the
                // player has been moved to a new start, so stop this turn here.
                if (checkExit()) {
                    return;
                }

                // If the player walked onto an enemy, that is a hit
                if (collides()) {
                    handleHit();
                    return;
                }

                // Enemies take their turn after a successful player move, but
                // only on their own schedule so the slime and ghost are slower.
                moveCount = moveCount + 1;
                if (moveCount % getSlimeEvery() == 0) {
                    slimeMove();
                }
                if (moveCount % getGhostEvery() == 0) {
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
     * Skips forward to the next level (for demonstration). It does nothing on
     * the last level, and does nothing once the game is won or over.
     */
    public void skipLevel() {
        if (!started || gameWon || gameOver) {
            return;
        }
        if (currentLevel < NUM_LEVELS - 1) {
            loadLevel(currentLevel + 1);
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
     * Checks whether the player reached the exit holding the key. If so it
     * either loads the next level automatically or wins the game on the last
     * level. It returns true when the level changed or was won (so the caller
     * can stop the enemy turn), and false otherwise.
     */
    private boolean checkExit() {
        if (playerRow == exitRow && playerCol == exitCol && keyCollected) {
            // Reward a legitimately completed level with one extra life,
            // but never go above the starting maximum.
            if (lives < START_LIVES) {
                lives = lives + 1;
            }
            if (currentLevel < NUM_LEVELS - 1) {
                loadLevel(currentLevel + 1);
            } else {
                gameWon = true;
            }
            return true;
        }
        return false;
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
     * Puts the player and both enemies back at their starting tiles for the
     * current level. Collected items, the score and the lives are left alone.
     */
    private void resetPositions() {
        playerRow = START_ROW;
        playerCol = START_COL;

        slimeRow = slimeRowByLevel[currentLevel];
        slimeCol = slimeColByLevel[currentLevel];
        slimeDir = 1;
        slimeFrame = 0;

        ghostRow = ghostRowByLevel[currentLevel];
        ghostCol = ghostColByLevel[currentLevel];
    }
}

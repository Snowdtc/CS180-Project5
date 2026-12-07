/**
 * GameState class
 * A simple snapshot of the parts of the game that change during a player's
 * turn. One of these is pushed onto the undo stack before every successful
 * move so the turn could later be rolled back. The coin-active array is
 * copied so each snapshot keeps its own independent record.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
public class GameState {

    // Player position
    private int playerRow;
    private int playerCol;

    // Slime position, direction and animation frame
    private int slimeRow;
    private int slimeCol;
    private int slimeDir;
    private int slimeFrame;

    // Ghost position
    private int ghostRow;
    private int ghostCol;

    // Score and lives
    private int score;
    private int lives;

    // Which coins are still active (a copy, not a shared reference)
    private boolean[] coinActive;

    // Whether the key has been collected
    private boolean keyCollected;

    // The movement counter (used by the enemy schedule)
    private int moveCount;

    // The current level
    private int currentLevel;

    // Game conditions that can change during a turn
    private boolean gameOver;
    private boolean gameWon;

    /*
     * Builds a snapshot from the current values. The coin-active array is
     * copied element by element so changing the live game afterwards does not
     * change this saved snapshot.
     */
    public GameState(int playerRow, int playerCol,
                     int slimeRow, int slimeCol, int slimeDir, int slimeFrame,
                     int ghostRow, int ghostCol,
                     int score, int lives,
                     boolean[] coinActive, boolean keyCollected,
                     int moveCount, int currentLevel,
                     boolean gameOver, boolean gameWon) {
        this.playerRow = playerRow;
        this.playerCol = playerCol;
        this.slimeRow = slimeRow;
        this.slimeCol = slimeCol;
        this.slimeDir = slimeDir;
        this.slimeFrame = slimeFrame;
        this.ghostRow = ghostRow;
        this.ghostCol = ghostCol;
        this.score = score;
        this.lives = lives;
        this.keyCollected = keyCollected;
        this.moveCount = moveCount;
        this.currentLevel = currentLevel;
        this.gameOver = gameOver;
        this.gameWon = gameWon;

        // Copy the coin flags into a new array (do not share the reference)
        this.coinActive = new boolean[coinActive.length];
        for (int i = 0; i < coinActive.length; i++) {
            this.coinActive[i] = coinActive[i];
        }
    }

    // Getters so a future undo (and tests) can read the saved values
    public int getPlayerRow() {
        return playerRow;
    }

    public int getPlayerCol() {
        return playerCol;
    }

    public int getSlimeRow() {
        return slimeRow;
    }

    public int getSlimeCol() {
        return slimeCol;
    }

    public int getSlimeDir() {
        return slimeDir;
    }

    public int getSlimeFrame() {
        return slimeFrame;
    }

    public int getGhostRow() {
        return ghostRow;
    }

    public int getGhostCol() {
        return ghostCol;
    }

    public int getScore() {
        return score;
    }

    public int getLives() {
        return lives;
    }

    public boolean isKeyCollected() {
        return keyCollected;
    }

    public int getMoveCount() {
        return moveCount;
    }

    public int getCurrentLevel() {
        return currentLevel;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isGameWon() {
        return gameWon;
    }

    // Returns a copy of the saved coin flags so callers cannot change them
    public boolean[] getCoinActive() {
        boolean[] copy = new boolean[coinActive.length];
        for (int i = 0; i < coinActive.length; i++) {
            copy[i] = coinActive[i];
        }
        return copy;
    }
}

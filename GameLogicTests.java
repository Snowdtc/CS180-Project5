
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GameLogicTests {

    @Test
    public void testInitialScore() {
        GameLogic game = new GameLogic();
        assertEquals(0, game.getScore());
    }

    @Test
    public void testInitialLives() {
        GameLogic game = new GameLogic();
        assertEquals(3, game.getLives());
    }

    @Test
    public void testLevelCount() {
        GameLogic game = new GameLogic();
        assertEquals(3, game.getLevelCount());
    }

    @Test
    public void testInitialKey() {
        GameLogic game = new GameLogic();
        assertFalse(game.isKeyCollected());
    }

    @Test
    public void testInitialCoins() {
        GameLogic game = new GameLogic();

        for (int i = 0; i < game.getCoinCount(); i++) {
            assertTrue(game.isCoinActive(i));
        }
    }

    @Test
    public void testInitialUndoCount() {
        GameLogic game = new GameLogic();
        assertEquals(0, game.getUndoCount());
    }

    @Test
    public void testEmptyUndo() {
        GameLogic game = new GameLogic();

        int row = game.getPlayerRow();
        int col = game.getPlayerCol();

        game.undo();

        assertEquals(row, game.getPlayerRow());
        assertEquals(col, game.getPlayerCol());
        assertEquals(0, game.getUndoCount());
    }

    @Test
    public void testValidMovement() {
        GameLogic game = new GameLogic();
        game.startGame();

        game.movePlayer(0, 1);

        assertEquals(1, game.getPlayerRow());
        assertEquals(2, game.getPlayerCol());
    }

    @Test
    public void testWallCollision() {
        GameLogic game = new GameLogic();
        game.startGame();

        game.movePlayer(-1, 0);

        assertEquals(1, game.getPlayerRow());
        assertEquals(1, game.getPlayerCol());
    }

    @Test
    public void testTitleScreenMovement() {
        GameLogic game = new GameLogic();

        game.movePlayer(0, 1);

        assertFalse(game.isStarted());
        assertEquals(1, game.getPlayerRow());
        assertEquals(1, game.getPlayerCol());
    }

    @Test
    public void testSkipLevel() {
        GameLogic game = new GameLogic();
        game.startGame();

        assertEquals(1, game.getLevel());

        game.skipLevel();

        assertEquals(2, game.getLevel());
    }

    @Test
    public void testRestart() {
        GameLogic game = new GameLogic();
        game.startGame();

        game.skipLevel();
        game.movePlayer(0, 1);
        game.restart();

        assertEquals(1, game.getLevel());
        assertEquals(0, game.getScore());
        assertEquals(3, game.getLives());
        assertEquals(1, game.getPlayerRow());
        assertEquals(1, game.getPlayerCol());
        assertFalse(game.isKeyCollected());
        assertFalse(game.isGameOver());
        assertFalse(game.isGameWon());
    }

    @Test
    public void testUndoMovement() {
        GameLogic game = new GameLogic();
        game.startGame();

        game.movePlayer(0, 1);

        assertEquals(2, game.getPlayerCol());
        assertEquals(1, game.getUndoCount());

        game.undo();

        assertEquals(1, game.getPlayerRow());
        assertEquals(1, game.getPlayerCol());
        assertEquals(0, game.getUndoCount());
    }

    @Test
    public void testMultipleUndos() {
        GameLogic game = new GameLogic();
        game.startGame();

        game.movePlayer(0, 1);
        game.movePlayer(0, 1);

        assertEquals(3, game.getPlayerCol());
        assertEquals(2, game.getUndoCount());

        game.undo();

        assertEquals(2, game.getPlayerCol());
        assertEquals(1, game.getUndoCount());

        game.undo();

        assertEquals(1, game.getPlayerCol());
        assertEquals(0, game.getUndoCount());
    }

    @Test
    public void testBlockedMoveUndo() {
        GameLogic game = new GameLogic();
        game.startGame();

        game.movePlayer(-1, 0);

        assertEquals(0, game.getUndoCount());

        game.movePlayer(0, 1);

        assertEquals(1, game.getUndoCount());

        game.movePlayer(1, 0);

        assertEquals(1, game.getUndoCount());
    }

    @Test
    public void testUndoCoin() {
        GameLogic game = new GameLogic();
        game.startGame();

        game.skipLevel();
        game.skipLevel();

        assertTrue(game.isCoinActive(0));

        game.movePlayer(0, 1);

        assertEquals(10, game.getScore());
        assertFalse(game.isCoinActive(0));

        game.undo();

        assertEquals(0, game.getScore());
        assertTrue(game.isCoinActive(0));
        assertEquals(1, game.getPlayerCol());
        assertEquals(0, game.getUndoCount());
    }
}

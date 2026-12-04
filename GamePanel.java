import javax.swing.*;
import java.awt.*;

/**
 * GamePanel class
 * The main drawing surface for the maze adventure game.
 * Draws the maze layout using GameLogic.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
public class GamePanel extends JPanel {

    // Colors for drawing
    private static final Color WALL_COLOR = Color.decode("#4a2c17");
    private static final Color PATH_COLOR = Color.decode("#d4b896");

    // Reference to the game logic (holds maze data)
    private GameLogic logic;

    // Constructor
    public GamePanel(GameLogic logic) {
        this.logic = logic;
        setBackground(Color.BLACK);
        setPreferredSize(new Dimension(Main.SCREEN_WIDTH, Main.SCREEN_HEIGHT));
    }

    // Paints the maze
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int tileSize = logic.getTileSize();
        int rows = logic.getRows();
        int cols = logic.getCols();

        // Loop through each cell and draw walls or paths
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int x = c * tileSize;
                int y = r * tileSize;

                if (logic.getTile(r, c) == GameLogic.WALL) {
                    g.setColor(WALL_COLOR);
                } else {
                    g.setColor(PATH_COLOR);
                }
                g.fillRect(x, y, tileSize, tileSize);
            }
        }
    }
}

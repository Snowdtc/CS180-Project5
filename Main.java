import javax.swing.*;
import java.awt.*;

/**
 * Main class
 * Creates and displays the game window for a 2D maze adventure game.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
public class Main {

    // Window dimensions
    public static final int SCREEN_WIDTH = 800;
    public static final int SCREEN_HEIGHT = 600;

    // Game title
    public static final String GAME_TITLE = "Maze Adventure";

    // Main method for the program
    public static void main(String[] args) {
        createGUI();
    }

    /*
     * Sets up the JFrame and adds the GamePanel.
     */
    private static void createGUI() {
        SwingUtilities.invokeLater(() -> {
            // Initialize the JFrame
            JFrame frame = new JFrame(GAME_TITLE);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            // Initialize the game logic (holds maze data)
            GameLogic logic = new GameLogic();

            // Initialize and add the GamePanel
            GamePanel panel = new GamePanel(logic);
            frame.add(panel);

            // Size the window to fit the panel exactly (prevents clipping)
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setResizable(false);

            // Make the window visible
            frame.setVisible(true);
        });
    }
}

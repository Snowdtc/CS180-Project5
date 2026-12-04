import javax.swing.*;
import java.awt.*;

/**
 * GamePanel class
 * The main drawing surface for the maze adventure game.
 * Extends JPanel to provide a custom painting area.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
public class GamePanel extends JPanel {

    // Background color of the game panel
    private static final Color BACKGROUND_COLOR = Color.decode("#2f7a30");

    // Constructor
    public GamePanel() {
        setBackground(BACKGROUND_COLOR);
        setPreferredSize(new Dimension(Main.SCREEN_WIDTH, Main.SCREEN_HEIGHT));
    }

    // Paints the panel
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // Game rendering will be added here later
    }
}

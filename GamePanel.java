import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * GamePanel class
 * The main drawing surface for the maze adventure game.
 * Draws the maze and the player, and handles arrow-key movement.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
public class GamePanel extends JPanel {

    // Colors for drawing
    private static final Color WALL_COLOR = Color.decode("#4a2c17");
    private static final Color PATH_COLOR = Color.decode("#d4b896");

    // Sprite sheet layout for player.png (6 columns x 7 rows of 40x64 frames)
    private static final int FRAME_WIDTH = 40;
    private static final int FRAME_HEIGHT = 64;
    private static final int FRAME_ROW = 0;       // use the first row of frames
    private static final int FRAME_COL_A = 0;     // first walking frame
    private static final int FRAME_COL_B = 1;     // second walking frame

    // Reference to the game logic (holds maze and player data)
    private GameLogic logic;

    // The loaded sprite sheet image (read once)
    private BufferedImage playerSheet;

    // Which walking frame to show right now (0 or 1)
    private int animFrame = 0;

    // Constructor
    public GamePanel(GameLogic logic) {
        this.logic = logic;
        setBackground(Color.BLACK);
        setPreferredSize(new Dimension(Main.SCREEN_WIDTH, Main.SCREEN_HEIGHT));

        // Load the player sprite sheet once when the panel is created
        loadPlayerImage();

        // Allow this panel to receive keyboard input
        setFocusable(true);

        // Listen for arrow keys and move the player
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKey(e.getKeyCode());
            }
        });
    }

    /*
     * Reads player.png (in the project folder) into the playerSheet image.
     * If the file is missing, it prints a message and the game still runs.
     */
    private void loadPlayerImage() {
        try {
            playerSheet = ImageIO.read(new File("player.png"));
        } catch (Exception e) {
            System.out.println("Could not load player.png: " + e.getMessage());
            playerSheet = null;
        }
    }

    /*
     * Moves the player one tile based on the arrow key pressed.
     * If the move actually changes the position (not blocked by a wall),
     * it switches to the other walking frame, then repaints the panel.
     */
    private void handleKey(int keyCode) {
        int oldRow = logic.getPlayerRow();
        int oldCol = logic.getPlayerCol();

        if (keyCode == KeyEvent.VK_UP) {
            logic.movePlayer(-1, 0);
        } else if (keyCode == KeyEvent.VK_DOWN) {
            logic.movePlayer(1, 0);
        } else if (keyCode == KeyEvent.VK_LEFT) {
            logic.movePlayer(0, -1);
        } else if (keyCode == KeyEvent.VK_RIGHT) {
            logic.movePlayer(0, 1);
        }

        // Only animate when the player really moved into a new tile
        boolean moved = (logic.getPlayerRow() != oldRow) || (logic.getPlayerCol() != oldCol);
        if (moved) {
            animFrame = (animFrame + 1) % 2;
        }

        // Redraw the panel to show the new position
        repaint();
    }

    // Paints the maze and the player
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

        // Draw the adventurer on top of the maze
        drawPlayer(g, tileSize);
    }

    /*
     * Draws one individual character frame from the sprite sheet inside the
     * tile where the player currently is. The frame is scaled down so that it
     * fits within the square tile and is centered horizontally.
     */
    private void drawPlayer(Graphics g, int tileSize) {
        int x = logic.getPlayerCol() * tileSize;
        int y = logic.getPlayerRow() * tileSize;

        // Nothing to draw if the image failed to load
        if (playerSheet == null) {
            return;
        }

        // Pick which frame column to show based on the animation step
        int frameCol = (animFrame == 0) ? FRAME_COL_A : FRAME_COL_B;
        int srcX = frameCol * FRAME_WIDTH;
        int srcY = FRAME_ROW * FRAME_HEIGHT;

        // Extract just this single character frame from the sheet
        BufferedImage frame = playerSheet.getSubimage(srcX, srcY, FRAME_WIDTH, FRAME_HEIGHT);

        // The frame is taller than it is wide, so scale it to the tile height
        // and center it horizontally within the tile.
        int drawW = FRAME_WIDTH * tileSize / FRAME_HEIGHT;
        int drawX = x + (tileSize - drawW) / 2;
        g.drawImage(frame, drawX, y, drawW, tileSize, null);
    }
}

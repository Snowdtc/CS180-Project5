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
 * Draws the status bar, the maze, the coins, the key, the exit door and
 * the player, and handles arrow-key movement.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
public class GamePanel extends JPanel {

    // Colors for drawing
    private static final Color WALL_COLOR = Color.decode("#4a2c17");
    private static final Color PATH_COLOR = Color.decode("#d4b896");
    private static final Color BAR_COLOR = Color.decode("#222222");
    private static final Color BAR_TEXT_COLOR = Color.WHITE;

    // Sprite sheet layout for player.png (6 columns x 7 rows of 40x64 frames)
    private static final int FRAME_WIDTH = 40;
    private static final int FRAME_HEIGHT = 64;
    private static final int FRAME_ROW = 0;       // use the first row of frames
    private static final int FRAME_COL_A = 0;     // first walking frame
    private static final int FRAME_COL_B = 1;     // second walking frame

    // Sprite sheet layout for slime.png (3 frames side by side, each 28 x 32)
    private static final int SLIME_FRAME_WIDTH = 28;
    private static final int SLIME_FRAME_HEIGHT = 32;

    // Height (in pixels) of the status bar drawn above the maze
    private static final int STATUS_BAR_HEIGHT = 40;

    // Reference to the game logic (holds maze and player data)
    private GameLogic logic;

    // The loaded sprite sheet image (read once)
    private BufferedImage playerSheet;

    // The item and enemy images (each read once)
    private BufferedImage coinImage;
    private BufferedImage keyImage;
    private BufferedImage doorImage;
    private BufferedImage slimeImage;
    private BufferedImage ghostImage;

    // Which walking frame to show right now (0 or 1)
    private int animFrame = 0;

    // Constructor
    public GamePanel(GameLogic logic) {
        this.logic = logic;
        setBackground(Color.BLACK);

        // Make the panel one status-bar taller than the maze so the maze
        // is never clipped by the bar drawn on top of it.
        setPreferredSize(new Dimension(Main.SCREEN_WIDTH,
                Main.SCREEN_HEIGHT + STATUS_BAR_HEIGHT));

        // Load the player sprite sheet and the item images once
        loadPlayerImage();
        loadItemImages();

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
     * Reads the coin, key and door images once when the panel is created.
     */
    private void loadItemImages() {
        coinImage = loadImageFile("coin.png");
        keyImage = loadImageFile("key.png");
        doorImage = loadImageFile("door.png");
        slimeImage = loadImageFile("slime.png");
        ghostImage = loadImageFile("ghost.png");
    }

    /*
     * Helper that loads one image file and returns null if it fails.
     */
    private BufferedImage loadImageFile(String fileName) {
        try {
            return ImageIO.read(new File(fileName));
        } catch (Exception e) {
            System.out.println("Could not load " + fileName + ": " + e.getMessage());
            return null;
        }
    }

    /*
     * Moves the player one tile based on the arrow key pressed.
     * If the move actually changes the position (not blocked by a wall),
     * it switches to the other walking frame, then repaints the panel.
     */
    private void handleKey(int keyCode) {
        // On the title screen, only ENTER does anything (it starts the game).
        if (!logic.isStarted()) {
            if (keyCode == KeyEvent.VK_ENTER) {
                logic.startGame();
                animFrame = 0;   // start the walk animation fresh
                repaint();
            }
            return;
        }

        // On an ending screen, R restarts and U undoes the last move (only
        // when previous states are available). Undo is blocked after a win,
        // which undo() itself handles, and is blocked on the title screen.
        if (logic.isGameOver() || logic.isGameWon()) {
            if (keyCode == KeyEvent.VK_R) {
                logic.restart();
                animFrame = 0;   // reset the walk animation on a new run
                repaint();
            } else if (keyCode == KeyEvent.VK_U) {
                logic.undo();
                repaint();
            }
            return;
        }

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
        } else if (keyCode == KeyEvent.VK_N) {
            // N skips forward to the next level (for demonstration)
            logic.skipLevel();
            repaint();
            return;
        } else if (keyCode == KeyEvent.VK_U) {
            // U rolls back the most recent saved turn (if any is available)
            logic.undo();
            repaint();
            return;
        }

        // Only animate when the player really moved into a new tile
        boolean moved = (logic.getPlayerRow() != oldRow) || (logic.getPlayerCol() != oldCol);
        if (moved) {
            animFrame = (animFrame + 1) % 2;
        }

        // Redraw the panel to show the new position
        repaint();
    }

    // Paints the status bar, the maze, the items and the player
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // The title screen replaces the maze until the player presses ENTER
        if (!logic.isStarted()) {
            drawTitleScreen(g);
            return;
        }

        // A full-screen ending message replaces the maze when the run ends
        if (logic.isGameOver() || logic.isGameWon()) {
            drawEndScreen(g);
            return;
        }

        // Draw the status bar first (it sits at the top, above the maze)
        drawStatusBar(g);

        int tileSize = logic.getTileSize();
        int rows = logic.getRows();
        int cols = logic.getCols();

        // Loop through each cell and draw walls or paths, shifted down by
        // the height of the status bar.
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int x = c * tileSize;
                int y = r * tileSize + STATUS_BAR_HEIGHT;

                if (logic.getTile(r, c) == GameLogic.WALL) {
                    g.setColor(WALL_COLOR);
                } else {
                    g.setColor(PATH_COLOR);
                }
                g.fillRect(x, y, tileSize, tileSize);
            }
        }

        // Draw the exit door on its tile
        drawItem(g, doorImage, logic.getExitRow(), logic.getExitCol(), tileSize);

        // Draw every coin that is still active
        for (int i = 0; i < logic.getCoinCount(); i++) {
            if (logic.isCoinActive(i)) {
                drawItem(g, coinImage, logic.getCoinRow(i), logic.getCoinCol(i), tileSize);
            }
        }

        // Draw the key if it has not been collected yet
        if (!logic.isKeyCollected()) {
            drawItem(g, keyImage, logic.getKeyRow(), logic.getKeyCol(), tileSize);
        }

        // Draw the two enemies
        drawSlime(g, tileSize);
        drawItem(g, ghostImage, logic.getGhostRow(), logic.getGhostCol(), tileSize);

        // Draw the adventurer on top of everything
        drawPlayer(g, tileSize);
    }

    /*
     * Draws the slime using one frame from its sprite sheet. The frame chosen
     * comes from the game logic, so the slime appears to animate as it moves.
     */
    private void drawSlime(Graphics g, int tileSize) {
        if (slimeImage == null) {
            return;
        }

        // Pick the current slime frame (0, 1 or 2) from the sheet
        int frame = logic.getSlimeFrame();
        int srcX = frame * SLIME_FRAME_WIDTH;
        BufferedImage part = slimeImage.getSubimage(srcX, 0, SLIME_FRAME_WIDTH, SLIME_FRAME_HEIGHT);

        int tileX = logic.getSlimeCol() * tileSize;
        int tileY = logic.getSlimeRow() * tileSize + STATUS_BAR_HEIGHT;

        // The slime is wide and short, so fit it to the tile width and center it
        double scale = (double) tileSize / SLIME_FRAME_WIDTH;
        int drawW = (int) (SLIME_FRAME_WIDTH * scale);
        int drawH = (int) (SLIME_FRAME_HEIGHT * scale);
        int drawX = tileX + (tileSize - drawW) / 2;
        int drawY = tileY + (tileSize - drawH) / 2;

        g.drawImage(part, drawX, drawY, drawW, drawH, null);
    }

    /*
     * Draws the score and key status in the bar across the top of the panel.
     * Also shows a short message when the level is finished.
     */
    private void drawStatusBar(Graphics g) {
        // Bar background
        g.setColor(BAR_COLOR);
        g.fillRect(0, 0, getWidth(), STATUS_BAR_HEIGHT);

        // Score and key text
        g.setColor(BAR_TEXT_COLOR);
        g.setFont(new Font("SansSerif", Font.BOLD, 18));

        String levelText = "Level: " + logic.getLevel() + "/" + logic.getLevelCount();
        String scoreText = "Score: " + logic.getScore();
        String keyText = logic.isKeyCollected() ? "Key: got it" : "Key: none";
        String livesText = "Lives: " + logic.getLives();
        String undoText = "Undo: " + logic.getUndoCount();
        g.drawString(levelText, 10, 26);
        g.drawString(scoreText, 130, 26);
        g.drawString(keyText, 270, 26);
        g.drawString(livesText, 420, 26);
        g.drawString(undoText, 520, 26);

        // Status message on the right side
        if (logic.isGameOver()) {
            g.setColor(Color.RED);
            g.drawString("GAME OVER", 600, 26);
        } else if (logic.isGameWon()) {
            g.setColor(Color.GREEN);
            g.drawString("YOU WIN!", 600, 26);
        }
    }

    /*
     * Draws one item image inside the tile at the given row and column.
     * The image is scaled to fit the square tile while keeping its shape,
     * and is centered. Does nothing if the image is missing.
     */
    private void drawItem(Graphics g, BufferedImage img, int row, int col, int tileSize) {
        if (img == null) {
            return;
        }

        int tileX = col * tileSize;
        int tileY = row * tileSize + STATUS_BAR_HEIGHT;

        // Figure out the size that fits the whole image inside the tile
        int iw = img.getWidth();
        int ih = img.getHeight();
        double scale = Math.min((double) tileSize / iw, (double) tileSize / ih);
        int drawW = (int) (iw * scale);
        int drawH = (int) (ih * scale);

        // Center the image inside the tile
        int drawX = tileX + (tileSize - drawW) / 2;
        int drawY = tileY + (tileSize - drawH) / 2;

        g.drawImage(img, drawX, drawY, drawW, drawH, null);
    }

    /*
     * Draws one individual character frame from the sprite sheet inside the
     * tile where the player currently is. The frame is scaled down so that it
     * fits within the square tile and is centered horizontally.
     */
    private void drawPlayer(Graphics g, int tileSize) {
        int x = logic.getPlayerCol() * tileSize;
        int y = logic.getPlayerRow() * tileSize + STATUS_BAR_HEIGHT;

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

    /*
     * Draws the title screen shown before the player presses ENTER. It uses
     * the same brown/tan theme and shows the character images, the controls,
     * the objective and a prompt to start.
     */
    private void drawTitleScreen(Graphics g) {
        int w = getWidth();
        int h = getHeight();

        // Solid brown background
        g.setColor(WALL_COLOR);
        g.fillRect(0, 0, w, h);

        // Title text
        drawCenteredString(g, "Maze Adventure", 70, new Font("SansSerif", Font.BOLD, 44), PATH_COLOR);

        // Show the character images: the adventurer, a slime and the ghost
        if (playerSheet != null) {
            BufferedImage hero = playerSheet.getSubimage(FRAME_COL_A * FRAME_WIDTH,
                    FRAME_ROW * FRAME_HEIGHT, FRAME_WIDTH, FRAME_HEIGHT);
            drawFitCentered(g, hero, w / 2 - 120, 165, 100);
        }
        if (slimeImage != null) {
            BufferedImage blob = slimeImage.getSubimage(0, 0, SLIME_FRAME_WIDTH, SLIME_FRAME_HEIGHT);
            drawFitCentered(g, blob, w / 2, 165, 90);
        }
        drawFitCentered(g, ghostImage, w / 2 + 120, 165, 100);

        // Instructions and objective
        Font body = new Font("SansSerif", Font.PLAIN, 20);
        int line = 250;
        int gap = 28;
        drawCenteredString(g, "Arrows move the adventurer", line, body, PATH_COLOR);
        drawCenteredString(g, "Collect the key, then reach the door", line + gap, body, PATH_COLOR);
        drawCenteredString(g, "Grab coins (+10 each) and avoid the enemies", line + gap * 2, body, PATH_COLOR);
        drawCenteredString(g, "You have three lives", line + gap * 3, body, PATH_COLOR);
        drawCenteredString(g, "Objective: clear all three levels to win", line + gap * 4, body, PATH_COLOR);
        drawCenteredString(g, "Tip: press N to skip a level", line + gap * 5, body, PATH_COLOR);
        drawCenteredString(g, "Press U to undo your last move", line + gap * 6, body, PATH_COLOR);

        // Start prompt
        drawCenteredString(g, "Press ENTER to start", 490,
                new Font("SansSerif", Font.BOLD, 26), Color.WHITE);
    }

    /*
     * Draws a full-screen ending message. It shows either GAME OVER or YOU
     * WIN with the final score and a prompt to press R to restart.
     */
    private void drawEndScreen(Graphics g) {
        int w = getWidth();
        int h = getHeight();

        // Solid brown background
        g.setColor(WALL_COLOR);
        g.fillRect(0, 0, w, h);

        // Heading (win or lose) in the matching color
        String heading = logic.isGameWon() ? "YOU WIN!" : "GAME OVER";
        Color headColor = logic.isGameWon() ? Color.GREEN : Color.RED;
        drawCenteredString(g, heading, 200, new Font("SansSerif", Font.BOLD, 52), headColor);

        // Final score
        drawCenteredString(g, "Final Score: " + logic.getScore(), 290,
                new Font("SansSerif", Font.BOLD, 28), PATH_COLOR);

        // Restart prompt
        drawCenteredString(g, "Press R to play again", 380,
                new Font("SansSerif", Font.BOLD, 24), Color.WHITE);
    }

    /*
     * Draws a string horizontally centered at the given vertical position.
     */
    private void drawCenteredString(Graphics g, String text, int y, Font font, Color color) {
        g.setFont(font);
        g.setColor(color);
        FontMetrics fm = g.getFontMetrics(font);
        int x = (getWidth() - fm.stringWidth(text)) / 2;
        g.drawString(text, x, y);
    }

    /*
     * Draws an image scaled to fit inside a box of the given size, centered on
     * the point (cx, cy). Does nothing if the image is missing.
     */
    private void drawFitCentered(Graphics g, BufferedImage img, int cx, int cy, int box) {
        if (img == null) {
            return;
        }
        int iw = img.getWidth();
        int ih = img.getHeight();
        double scale = Math.min((double) box / iw, (double) box / ih);
        int drawW = (int) (iw * scale);
        int drawH = (int) (ih * scale);
        g.drawImage(img, cx - drawW / 2, cy - drawH / 2, drawW, drawH, null);
    }
}

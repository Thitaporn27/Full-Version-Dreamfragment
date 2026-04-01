package dreamfragment;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

// Inheritance + Polymorphism - StrawberryMonster สืบทอดจาก Enemy และ Override draw()
public class StrawberryMonster extends Enemy {

    // Shared sprite sheet with JellySlime (both live in enimies.png)
    static BufferedImage enemySheet;
    static boolean sheetLoaded = false;

    static {
        try {
            enemySheet = ImageIO.read(new File("assets/enimies.png"));
            sheetLoaded = true;
        } catch (Exception e) {
            sheetLoaded = false;
        }
    }

    // enimies.png layout (916x640):
    //   Strawberry Monster: row 0, y=66..286 (height=220), 4 frames, each ~229px wide
    //   Jelly Slime:        row 1, y=351..553 (height=202), 4 frames
    private static final int STRAW_Y  = 66;
    private static final int STRAW_H  = 220;
    private static final int FRAME_W  = 229;  // 916/4 = 229
    private static final int NUM_FRAMES = 4;

    public StrawberryMonster(int x, int y) {
        super(x, y, 56, 56, 2, 2, 1);
        this.patrolRange = 100;
    }

    // Overriding - Override draw() ของ Enemy
    @Override
    public void draw(Graphics2D g2d) {
        if (sheetLoaded && enemySheet != null) {
            int col = animFrame % NUM_FRAMES;
            int sx  = col * FRAME_W;

            Graphics2D g = (Graphics2D) g2d.create();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            if (!facingRight) {
                // Flip horizontally
                g.translate(x + width, y);
                g.scale(-1, 1);
                g.drawImage(enemySheet,
                        0, 0, width, height,
                        sx, STRAW_Y, sx + FRAME_W, STRAW_Y + STRAW_H,
                        null);
            } else {
                g.drawImage(enemySheet,
                        x, y, x + width, y + height,
                        sx, STRAW_Y, sx + FRAME_W, STRAW_Y + STRAW_H,
                        null);
            }
            g.dispose();
            return;
        }
        drawFallback(g2d);
    }

    private void drawFallback(Graphics2D g) {
        g.setColor(new Color(210, 50, 50));
        g.fillOval(x, y + 8, width, height - 12);
        g.setColor(new Color(60, 160, 60));
        g.fillOval(x + 10, y, 14, 14);
        g.fillOval(x + width / 2 - 7, y - 4, 14, 14);
        g.fillOval(x + width - 24, y, 14, 14);
        g.setColor(Color.BLACK);
        g.fillOval(x + 10, y + 20, 10, 10);
        g.fillOval(x + width - 20, y + 20, 10, 10);
        g.setStroke(new BasicStroke(3));
        g.drawLine(x + 8, y + 17, x + 20, y + 20);
        g.drawLine(x + width - 8, y + 17, x + width - 20, y + 20);
        g.setColor(new Color(210, 50, 50));
        g.fillOval(x + 6, y + height - 12, 14, 14);
        g.fillOval(x + width - 20, y + height - 12, 14, 14);
    }
}

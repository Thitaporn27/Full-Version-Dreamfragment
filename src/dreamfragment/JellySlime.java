package dreamfragment;
import java.awt.*;

// Inheritance + Polymorphism - JellySlime สืบทอดจาก Enemy
public class JellySlime extends Enemy {

    private int bounceTimer = 0;
    private int bounceOffset = 0;

    // Reuse the same sprite sheet loaded by StrawberryMonster
    // enimies.png layout:
    //   Jelly Slime: y=351..553 (height=202), 4 frames, each ~229px wide
    private static final int JELLY_Y    = 351;
    private static final int JELLY_H    = 202;
    private static final int FRAME_W    = 229;
    private static final int NUM_FRAMES = 4;

    public JellySlime(int x, int y) {
        super(x, y, 56, 52, 1, 1, 1);
        this.patrolRange = 80;
    }

    @Override
    public void update() {
        super.update();
        bounceTimer++;
        bounceOffset = (int)(Math.sin(bounceTimer * 0.15) * 4);
    }

    // Overriding - Override draw() ของ Enemy
    @Override
    public void draw(Graphics2D g2d) {
        // Use the shared sheet from StrawberryMonster
        if (StrawberryMonster.sheetLoaded && StrawberryMonster.enemySheet != null) {
            int col = animFrame % NUM_FRAMES;
            int sx  = col * FRAME_W;
            int dy  = bounceOffset; // gentle floating bounce

            Graphics2D g = (Graphics2D) g2d.create();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            if (!facingRight) {
                g.translate(x + width, y + dy);
                g.scale(-1, 1);
                g.drawImage(StrawberryMonster.enemySheet,
                        0, 0, width, height,
                        sx, JELLY_Y, sx + FRAME_W, JELLY_Y + JELLY_H,
                        null);
            } else {
                g.drawImage(StrawberryMonster.enemySheet,
                        x, y + dy, x + width, y + height + dy,
                        sx, JELLY_Y, sx + FRAME_W, JELLY_Y + JELLY_H,
                        null);
            }
            g.dispose();
            return;
        }
        drawFallback(g2d);
    }

    private void drawFallback(Graphics2D g) {
        int by = bounceOffset;
        g.setColor(new Color(180, 130, 220));
        int[] xp = {x, x + width / 4, x + width / 2, x + 3 * width / 4, x + width, x + width - 5, x + 5};
        int[] yp = {y + 15 + by, y + 5 + by, y + by, y + 5 + by, y + 15 + by, y + height + by, y + height + by};
        g.fillPolygon(xp, yp, 7);
        g.setColor(new Color(220, 200, 240, 150));
        g.fillOval(x + 8, y + 8 + by, 14, 10);
        g.setColor(new Color(80, 40, 80));
        g.fillOval(x + 12, y + 20 + by, 10, 8);
        g.fillOval(x + width - 22, y + 20 + by, 10, 8);
        g.setColor(new Color(240, 160, 180, 150));
        g.fillOval(x + 6, y + 28 + by, 10, 6);
        g.fillOval(x + width - 16, y + 28 + by, 10, 6);
    }
}

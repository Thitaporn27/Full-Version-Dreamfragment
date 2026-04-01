package dreamfragment;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class Portal extends GameObject {

    // Portal.png layout (921x938):
    //  CLOSED      : y=48..267  (219px tall), centred in full width — 1 frame
    //  ACTIVATE    : y=348..563 (215px tall), 5 frames × 184px wide (Frame 1-5)
    //  IDLE VORTEX : y=662..907 (245px tall), 3 phases × 307px wide (Phase A/B/C)
    private static final int IMG_W = 921;

    // Closed row
    private static final int CLOSED_Y  = 48;
    private static final int CLOSED_H  = 219;
    private static final int CLOSED_X  = (IMG_W - 184) / 2; // centred, approx
    private static final int CLOSED_FW = 184;

    // Activate anim: 5 frames
    private static final int ACT_Y     = 348;
    private static final int ACT_H     = 215;
    private static final int ACT_FW    = 184;  // 921/5 ≈ 184
    private static final int ACT_FRAMES = 5;

    // Idle vortex: 3 phases looping
    private static final int IDLE_Y     = 662;
    private static final int IDLE_H     = 245;
    private static final int IDLE_FW    = 307;  // 921/3 ≈ 307
    private static final int IDLE_FRAMES = 3;

    private static BufferedImage portalImg;
    private static boolean loaded = false;

    static {
        try { portalImg = ImageIO.read(new File("assets/Portal.png")); loaded = true; }
        catch (Exception ignored) {}
    }

    private final int requiredFragments;
    private boolean activated = false;

    // Animation state
    private static final int TICKS_PER_FRAME = 8; // slower = smoother
    private int animTick  = 0;
    private int animFrame = 0;       // 0-4 for activate, 0-2 for idle
    private boolean activating = false; // playing the 5-frame intro sequence

    public Portal(int x, int y, int req) {
        super(x, y, 130, 150);
        this.requiredFragments = req;
    }

    public boolean isActivated() { return activated; }

    public void checkActivation(int fragments) {
        if (!activated && fragments >= requiredFragments) {
            activated = true;
            activating = true;
            animFrame = 0;
            animTick  = 0;
        }
    }

    @Override
    public void update() {
        if (!activated) return;

        animTick++;
        if (animTick >= TICKS_PER_FRAME) {
            animTick = 0;
            animFrame++;

            if (activating) {
                // Play through the 5 activation frames once
                if (animFrame >= ACT_FRAMES) {
                    activating = false;
                    animFrame  = 0; // switch to idle loop
                }
            } else {
                // Loop the 3 idle vortex phases
                animFrame = animFrame % IDLE_FRAMES;
            }
        }
    }

    @Override
    public void draw(Graphics2D g2d) {
        if (!loaded || portalImg == null) {
            drawFallback(g2d);
            return;
        }

        int sx, sy, sh, sw;

        if (!activated) {
            // Draw closed portal (centred frame)
            sx = CLOSED_X;
            sy = CLOSED_Y;
            sw = CLOSED_FW;
            sh = CLOSED_H;
        } else if (activating) {
            // 5-frame activation sequence
            sx = animFrame * ACT_FW;
            sy = ACT_Y;
            sw = ACT_FW;
            sh = ACT_H;
        } else {
            // 3-phase idle vortex loop
            sx = animFrame * IDLE_FW;
            sy = IDLE_Y;
            sw = IDLE_FW;
            sh = IDLE_H;
        }

        // Add a subtle glow when active
        if (activated) {
            float pulse = 0.5f + 0.5f * (float) Math.sin(System.currentTimeMillis() * 0.005);
            g2d.setColor(new Color(200, 160, 255, (int)(40 + pulse * 60)));
            g2d.fillOval(x - 15, y - 10, width + 30, height + 20);
        }

        g2d.drawImage(portalImg,
                x, y, x + width, y + height,
                sx, sy, sx + sw, sy + sh,
                null);
    }

    private void drawFallback(Graphics2D g) {
        if (!activated) {
            g.setColor(new Color(180, 140, 200, 160));
            g.fillOval(x + 10, y, width - 20, height);
            g.setColor(new Color(130, 90, 160));
            g.setStroke(new BasicStroke(3));
            g.drawOval(x + 10, y, width - 20, height);
        } else {
            float pulse = 0.5f + 0.5f * (float) Math.sin(System.currentTimeMillis() * 0.005);
            int alpha = (int)(160 + pulse * 90);
            g.setColor(new Color(160, 110, 255, alpha));
            g.fillOval(x, y, width, height);
            g.setColor(new Color(220, 180, 255));
            g.setStroke(new BasicStroke(4));
            g.drawOval(x, y, width, height);
        }
    }

    @Override public void onCollision(GameObject other) {}
}

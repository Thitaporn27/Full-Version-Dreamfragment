package dreamfragment;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class Platform extends GameObject {

    public enum TileType { COOKIE, DONUT, DARK_COOKIE, GROUND }

    private TileType tileType;

    // platflom.png — for floating platforms (COOKIE / DONUT / DARK_COOKIE)
    // Content: 4 cookie tiles at y=188..286 (h=98), each ~96px wide, x=69..453
    private static BufferedImage platSheet;
    private static boolean platLoaded = false;
    private static final int PLAT_SRC_X  = 69;
    private static final int PLAT_SRC_Y  = 188;
    private static final int PLAT_SRC_H  = 98;
    private static final int PLAT_TILE_W = 96;

    // tiles.png — for ground (GROUND)
    // Single strip at y=194..232 (h=38), donuts x=0..164, cookies x=164..598
    private static BufferedImage tileSheet;
    private static boolean tileLoaded = false;
    private static final int TILE_SRC_Y = 194;
    private static final int TILE_SRC_H = 38;

    static {
        try { platSheet = ImageIO.read(new File("assets/platflom.png")); platLoaded = true; }
        catch (Exception ignored) {}
        try { tileSheet = ImageIO.read(new File("assets/tiles.png")); tileLoaded = true; }
        catch (Exception ignored) {}
    }

    public Platform(int x, int y, int w, int h) {
        this(x, y, w, h, TileType.COOKIE);
    }

    public Platform(int x, int y, int w, int h, TileType type) {
        super(x, y, w, h);
        this.tileType = type;
    }

    @Override
    public void draw(Graphics2D g2d) {
        if (tileType == TileType.GROUND) {
            drawGround(g2d);
        } else {
            drawFloating(g2d);
        }
    }

    /** Ground platforms — tile the cookie/donut strip from tiles.png */
    private void drawGround(Graphics2D g2d) {
        if (tileLoaded && tileSheet != null) {
            int iw = tileSheet.getWidth();
            // Use the donut strip for the main ground (looks nicer)
            int srcX = 0;
            int srcW = iw; // use the full strip width and let it repeat
            int tileW = height; // square tiles based on platform height

            for (int tx = x; tx < x + width; tx += tileW) {
                int drawW = Math.min(tileW, x + width - tx);
                // Cycle through source strip
                int offset = ((tx - x) / tileW * tileW) % srcW;
                if (offset + drawW > srcW) offset = 0; // clamp
                g2d.drawImage(tileSheet,
                        tx, y, tx + drawW, y + height,
                        srcX + offset, TILE_SRC_Y,
                        srcX + offset + drawW, TILE_SRC_Y + TILE_SRC_H,
                        null);
            }
            return;
        }
        drawFallback(g2d);
    }

    /** Floating platforms — tile cookie blocks from platflom.png */
    private void drawFloating(Graphics2D g2d) {
        if (platLoaded && platSheet != null) {
            // Stretch / tile the 4-tile strip to fill the platform width
            int tileW = height; // use platform height as tile size (square)
            for (int tx = x; tx < x + width; tx += tileW) {
                int drawW = Math.min(tileW, x + width - tx);
                // Cycle through the 4 source tiles
                int tileIndex = ((tx - x) / tileW) % 4;
                int srcX = PLAT_SRC_X + tileIndex * PLAT_TILE_W;
                g2d.drawImage(platSheet,
                        tx, y, tx + drawW, y + height,
                        srcX, PLAT_SRC_Y,
                        srcX + PLAT_TILE_W, PLAT_SRC_Y + PLAT_SRC_H,
                        null);
            }
            return;
        }
        drawFallback(g2d);
    }

    private void drawFallback(Graphics2D g2d) {
        Color base = switch (tileType) {
            case DONUT  -> new Color(255, 200, 210);
            case GROUND -> new Color(200, 160, 80);
            default     -> new Color(200, 140, 80);
        };
        for (int tx = x; tx < x + width; tx += height) {
            int dw = Math.min(height, x + width - tx);
            g2d.setColor(base);
            g2d.fillRoundRect(tx + 1, y + 1, dw - 2, height - 2, 8, 8);
            g2d.setColor(base.darker());
            g2d.setStroke(new BasicStroke(1.5f));
            g2d.drawRoundRect(tx + 1, y + 1, dw - 2, height - 2, 8, 8);
        }
    }

    @Override public void update() {}
    @Override public void onCollision(GameObject other) {}
}
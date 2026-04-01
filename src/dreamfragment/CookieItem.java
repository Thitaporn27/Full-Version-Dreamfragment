package dreamfragment;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class CookieItem extends Item {
    private static BufferedImage itemSheet;
    private static boolean loaded = false;
    static {
        try { itemSheet = ImageIO.read(new File("assets/items.png")); loaded=true; }
        catch (Exception ignored) {}
    }

    public CookieItem(int x, int y) { super(x, y, 28, 28); }

    @Override
    protected void applyEffect(Player p) { p.addScore(10); }

    @Override
    public void draw(Graphics2D g2d) {
        int bob = (int)(Math.sin(bobTimer * 0.1) * 3);
        if (loaded && itemSheet != null) {
            try {
                int cw = itemSheet.getWidth() / 8;
                int ch = itemSheet.getHeight() / 4;
                g2d.drawImage(itemSheet, x, y+bob, x+width, y+height+bob,
                        0, ch, cw, ch*2, null);
                return;
            } catch (Exception ignored) {}
        }
        // Fallback
        g2d.setColor(new Color(190,130,70));
        g2d.fillRoundRect(x+2, y+2+bob, width-4, height-4, 8, 8);
        g2d.setColor(new Color(100,60,20));
        g2d.fillOval(x+6, y+7+bob, 5, 5);
        g2d.fillOval(x+14, y+12+bob, 5, 5);
        g2d.fillOval(x+8, y+16+bob, 4, 4);
    }

    @Override
    public void update() { super.update(); }
}
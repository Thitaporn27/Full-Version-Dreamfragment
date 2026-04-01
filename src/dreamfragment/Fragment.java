package dreamfragment;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class Fragment extends Item {
    private static BufferedImage lolSheet;
    private static boolean loaded = false;
    static {
        try { lolSheet = ImageIO.read(new File("assets/lollipop_house.png")); loaded=true; }
        catch (Exception ignored) {}
    }

    private static final Color[] GLOW  = {new Color(200,150,255), new Color(255,150,200), new Color(100,200,255)};
    private static final Color[] INNER = {new Color(160,100,230), new Color(230,100,160), new Color(60,160,230)};
    private final int colorIdx;

    public Fragment(int x, int y, int cidx) {
        super(x, y, 28, 28);
        this.colorIdx = cidx % 3;
    }

    @Override
    protected void applyEffect(Player p) { p.addFragment(); }

    @Override
    public void draw(Graphics2D g2d) {
        int bob = (int)(Math.sin(bobTimer * 0.1) * 4);
        int cx = x + 14, cy = y + 14 + bob;

        // Outer glow
        g2d.setColor(new Color(GLOW[colorIdx].getRed(), GLOW[colorIdx].getGreen(),
                GLOW[colorIdx].getBlue(), 80));
        g2d.fillOval(cx-16, cy-16, 32, 32);

        // Crystal diamond shape
        int[] px  = {cx, cx+10, cx,  cx-10};
        int[] py  = {cy-12, cy, cy+12, cy};
        g2d.setColor(GLOW[colorIdx]);
        g2d.fillPolygon(px, py, 4);

        // Inner highlight
        int[] px2 = {cx, cx+5, cx,  cx-5};
        int[] py2  = {cy-7, cy, cy+7, cy};
        g2d.setColor(new Color(255,255,255,160));
        g2d.fillPolygon(px2, py2, 4);

        // Outline
        g2d.setColor(INNER[colorIdx]);
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawPolygon(px, py, 4);

        // Sparkle dot
        g2d.setColor(Color.WHITE);
        g2d.fillOval(cx-2, cy-9, 4, 4);
    }

    @Override
    public void update() { super.update(); }
}

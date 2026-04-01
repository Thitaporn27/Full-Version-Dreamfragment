package dreamfragment;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class Lollipop extends Item {
    private static BufferedImage lolSheet;
    private static boolean loaded = false;
    static {
        try { lolSheet = ImageIO.read(new File("assets/lollipop_house.png")); loaded=true; }
        catch (Exception ignored) {}
    }

    private static final Color[] POP = {
            new Color(200,150,255), new Color(255,150,200),
            new Color(100,200,255), new Color(255,200,150), new Color(255,150,150)
    };
    private final int cidx;

    public Lollipop(int x, int y, int cidx) {
        super(x, y, 22, 34);
        this.cidx = cidx % 5;
    }

    @Override
    protected void applyEffect(Player p) { p.heal(1); }

    @Override
    public void draw(Graphics2D g2d) {
        int bob = (int)(Math.sin(bobTimer * 0.12) * 3);
        if (loaded && lolSheet != null) {
            try {
                int fw = lolSheet.getWidth() / 5;
                int fh = lolSheet.getHeight() / 3;
                g2d.drawImage(lolSheet, x, y+bob, x+width, y+height+bob,
                        cidx*fw, 0, (cidx+1)*fw, fh, null);
                return;
            } catch (Exception ignored) {}
        }
        // Fallback
        g2d.setColor(POP[cidx]);
        g2d.fillOval(x, y+bob, 22, 22);
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawArc(x+4, y+4+bob, 9, 9, 45, 200);
        g2d.setColor(new Color(180,130,80));
        g2d.setStroke(new BasicStroke(3));
        g2d.drawLine(x+11, y+22+bob, x+11, y+34+bob);
    }

    @Override
    public void update() { super.update(); }
}

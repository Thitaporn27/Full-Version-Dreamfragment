package dreamfragment;
import java.awt.*;
import java.util.Random;

public class Particle {
    private float x, y, vx, vy;
    private Color color;
    private int life, maxLife;
    private static final Random rand = new Random();

    public Particle(int x, int y, Color c) {
        this.x = x; this.y = y;
        this.vx = (rand.nextFloat() - 0.5f) * 6;
        this.vy = (rand.nextFloat() - 1f) * 6;
        this.color = c;
        this.maxLife = 30 + rand.nextInt(20);
        this.life = maxLife;
    }

    public void update() {
        x += vx; y += vy;
        vy += 0.2f;
        life--;
    }

    public void draw(Graphics2D g) {
        float alpha = (float)life / maxLife;
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(),
                (int)(alpha * 200)));
        int size = (int)(6 * alpha) + 2;
        g.fillOval((int)x - size/2, (int)y - size/2, size, size);
    }

    public boolean isAlive() { return life > 0; }
}

package dreamfragment;
import java.awt.Graphics2D;

// Interface Class - กำหนดว่าทุก object ที่วาดได้ต้องมีเมธอดนี้
public interface Drawable {
    void draw(Graphics2D g2d);
    void update();
}

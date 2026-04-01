package dreamfragment;
import java.awt.*;

// Abstract Class - คลาสต้นแบบที่ไม่สามารถสร้าง object ได้โดยตรง
public abstract class GameObject implements Drawable, Collidable {

    // Encapsulation - ซ่อนข้อมูลด้วย private/protected
    protected int x, y;
    protected int width, height;
    protected boolean active;

    public GameObject(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width  = width;
        this.height = height;
        this.active = true;
    }

    // Getter / Setter - Encapsulation
    public int getX() { return x; }
    public int getY() { return y; }
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }
    public int getWidth()   { return width; }
    public int getHeight()  { return height; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    // Abstract methods - คลาสลูกต้อง implement
    @Override
    public abstract void draw(Graphics2D g2d);

    @Override
    public abstract void update();

    @Override
    public abstract void onCollision(GameObject other);
}

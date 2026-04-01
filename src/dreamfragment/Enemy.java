package dreamfragment;
import java.awt.*;

// Abstract Class - Enemy เป็น template สำหรับศัตรูทุกประเภท
// Inheritance - Enemy สืบทอดจาก Entity
public abstract class Enemy extends Entity {

    protected int speed;
    protected int moveDir;
    protected int patrolRange;
    protected int startX;
    protected int damage;

    public Enemy(int x, int y, int width, int height, int hp, int speed, int damage) {
        super(x, y, width, height, hp);
        this.speed = speed;
        this.damage = damage;
        this.moveDir = 1;
        this.startX = x;
        this.patrolRange = 120;
    }

    public int getDamage() { return damage; }

    @Override
    public void move() {
        x += speed * moveDir;
        // Patrol back and forth
        if (x > startX + patrolRange) moveDir = -1;
        if (x < startX - patrolRange) moveDir = 1;
        facingRight = moveDir > 0;
    }

    @Override
    public void update() {
        move();
        animTimer++;
        if (animTimer > 10) { animTimer = 0; animFrame = (animFrame + 1) % 4; }
    }

    protected int animTimer = 0;
    protected int animFrame = 0;

    // Polymorphism - แต่ละศัตรูวาดตัวเองแตกต่างกัน
    @Override
    public abstract void draw(Graphics2D g2d);

    @Override
    public void onCollision(GameObject other) {
        // handled by GamePanel
    }
}
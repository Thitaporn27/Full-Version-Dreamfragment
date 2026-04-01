package dreamfragment;
import java.awt.*;

// Abstract Class ลูกของ GameObject สำหรับสิ่งมีชีวิตในเกม
public abstract class Entity extends GameObject {

    protected int hp;
    protected int maxHp;
    protected int velX, velY;
    protected boolean onGround;
    protected boolean facingRight;

    public Entity(int x, int y, int width, int height, int maxHp) {
        super(x, y, width, height);
        this.maxHp = maxHp;
        this.hp    = maxHp;
        this.facingRight = true;
    }

    public int getHp()    { return hp; }
    public int getMaxHp() { return maxHp; }
    public boolean isAlive() { return hp > 0; }

    public void takeDamage(int amount) {
        hp = Math.max(0, hp - amount);
        if (hp == 0) setActive(false);
    }

    // Overloading - เมธอดชื่อเดียวกันแต่ param ต่างกัน
    public void heal(int amount) {
        hp = Math.min(maxHp, hp + amount);
    }

    public void heal(int amount, boolean fullHeal) {
        if (fullHeal) hp = maxHp;
        else heal(amount);
    }

    public abstract void move();
}

package dreamfragment;
import java.awt.*;

public abstract class Item extends GameObject {
    protected boolean collected;
    protected int bobTimer;

    public Item(int x, int y, int w, int h) {
        super(x, y, w, h);
    }

    public boolean isCollected() { return collected; }

    public void collect() {
        collected = true;
        setActive(false);
    }

    @Override
    public void update() { bobTimer++; }

    @Override
    public void onCollision(GameObject other) {
        if (other instanceof Player && !collected) {
            collect();
            applyEffect((Player) other);
        }
    }

    protected abstract void applyEffect(Player p);
}

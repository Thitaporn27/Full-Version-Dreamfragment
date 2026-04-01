package dreamfragment;
import java.awt.Rectangle;

// Interface Class - กำหนดโครงสร้างที่คลาสต้องปฏิบัติตาม
public interface Collidable {
    Rectangle getBounds();
    void onCollision(GameObject other);
}

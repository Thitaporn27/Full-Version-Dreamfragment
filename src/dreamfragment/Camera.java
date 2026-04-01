package dreamfragment;
// Association - Camera ติดตาม Player
public class Camera {
    private int x, y;
    private int screenW, screenH;
    private int worldW, worldH;

    public Camera(int screenW, int screenH, int worldW, int worldH) {
        this.screenW = screenW;
        this.screenH = screenH;
        this.worldW  = worldW;
        this.worldH  = worldH;
    }

    public void follow(int targetX, int targetY) {
        x = targetX - screenW / 2;
        y = targetY - screenH / 2;
        // Clamp
        if (x < 0) x = 0;
        if (y < 0) y = 0;
        if (x > worldW - screenW) x = worldW - screenW;
        if (y > worldH - screenH) y = worldH - screenH;
    }

    public int getX() { return x; }
    public int getY() { return y; }
}
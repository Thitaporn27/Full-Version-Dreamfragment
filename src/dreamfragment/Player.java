package dreamfragment;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

// Inheritance - Player สืบทอดจาก Entity
public class Player extends Entity {

    // Encapsulation
    private EmotionType emotion;
    private int fragments;
    private int score;
    private int lives;

    // Sprite
    private BufferedImage spriteSheet;
    private int animFrame;
    private int animTimer;
    private boolean isAttacking;
    private int attackTimer;
    private int invincibleTimer;

    // Physics constants
    private static final int BASE_SPEED = 4;
    private static final int BASE_JUMP = -12;
    private static final int GRAVITY = 1;

    public Player(int x, int y) {
        super(x, y, 40, 38, 3); // hitbox 40x38 - smaller compact size
        this.emotion = EmotionType.HAPPY;
        this.fragments = 0;
        this.score = 0;
        this.lives = 3;
        loadSprite();
    }

    private void loadSprite() {
        try {
            spriteSheet = ImageIO.read(new File("assets/player.png"));
        } catch (Exception e) {
            spriteSheet = null;
        }
    }

    // Overriding - override move() จาก Entity
    @Override
    public void move() {
        x += velX;
        y += velY;

        // Gravity
        if (!onGround) {
            velY += GRAVITY;
            if (velY > 18)
                velY = 18;
        }
    }

    public void moveLeft() {
        velX = -(int) (BASE_SPEED * emotion.getSpeedMultiplier());
        facingRight = false;
    }

    public void moveRight() {
        velX = (int) (BASE_SPEED * emotion.getSpeedMultiplier());
        facingRight = true;
    }

    public void stopX() {
        velX = 0;
    }

    public void jump() {
        if (onGround) {
            velY = (int) (BASE_JUMP * emotion.getJumpMultiplier());
            onGround = false;
        }
    }

    public void attack() {
        if (!isAttacking) {
            isAttacking = true;
            attackTimer = 20;
        }
    }

    public boolean isAttacking() {
        return isAttacking;
    }

    public Rectangle getAttackBounds() {
        int atkW = 60;
        int atkX = facingRight ? x + width : x - atkW;
        return new Rectangle(atkX, y + 10, atkW, height - 20);
    }

    public int getAttackDamage() {
        return (int) (2 * emotion.getAttackMultiplier());
    }

    // Overloading - setEmotion ด้วย enum หรือ String
    public void setEmotion(EmotionType e) {
        this.emotion = e;
    }

    public void setEmotion(String name) {
        try {
            this.emotion = EmotionType.valueOf(name.toUpperCase());
        } catch (Exception ex) {
            this.emotion = EmotionType.HAPPY;
        }
    }

    public EmotionType getEmotion() {
        return emotion;
    }

    public int getFragments() {
        return fragments;
    }

    public void addFragment() {
        fragments++;
        score += 50;
    }

    public int getScore() {
        return score;
    }

    public void addScore(int v) {
        score += v;
    }

    public int getLives() {
        return lives;
    }

    public void loseLife() {
        lives--;
        hp = maxHp;
        invincibleTimer = 120;
        setActive(lives > 0);
    }

    public boolean isInvincible() {
        return invincibleTimer > 0;
    }

    @Override
    public void update() {
        if (attackTimer > 0) {
            attackTimer--;
            if (attackTimer == 0)
                isAttacking = false;
        }
        if (invincibleTimer > 0)
            invincibleTimer--;
        animTimer++;
        if (animTimer > 8) {
            animTimer = 0;
            animFrame = (animFrame + 1) % 3;
        } // 3 frames for walk
    }

    @Override
    public void draw(Graphics2D g2d) {
        Graphics2D g = (Graphics2D) g2d.create();

        if (invincibleTimer > 0 && (invincibleTimer / 5) % 2 == 0) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
        }

        if (!facingRight) {
            g.translate(x + width, y);
            g.scale(-1, 1);
            drawSprite(g, 0, 0);
        } else {
            drawSprite(g, x, y);
        }

        // ✨ Magical attack effect
        if (isAttacking) {
            // attackTimer counts DOWN from its max (≈15), use it for animation progress
            float progress = attackTimer / 15f; // 1.0 → 0.0 as attack plays out
            float alpha    = 0.3f + progress * 0.7f; // fade out as it completes

            // Center of effect
            int cx = facingRight ? x + width + 20 : x - 20;
            int cy = y + height / 2;
            Color base = getEmotionColor();

            // --- Outer glow ring ---
            int ringR = (int)(35 + (1f - progress) * 20); // grows outward
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.35f));
            g.setColor(new Color(255, 255, 255));
            g.setStroke(new BasicStroke(6f));
            g.drawOval(cx - ringR, cy - ringR, ringR * 2, ringR * 2);
            g.setColor(base);
            g.setStroke(new BasicStroke(3f));
            g.drawOval(cx - ringR + 4, cy - ringR + 4, (ringR - 4) * 2, (ringR - 4) * 2);

            // --- Filled inner burst ---
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.4f));
            int[] r1 = {ringR, ringR / 3}; // outer/inner radii for star
            int pts = 8;
            double baseAngle = -Math.PI * progress * 3; // rotate as fades
            int[] sx = new int[pts * 2], sy = new int[pts * 2];
            for (int i = 0; i < pts * 2; i++) {
                double a = baseAngle + i * Math.PI / pts;
                int r = r1[i % 2];
                sx[i] = cx + (int)(Math.cos(a) * r);
                sy[i] = cy + (int)(Math.sin(a) * r);
            }
            g.setColor(base);
            g.fillPolygon(sx, sy, pts * 2);

            // --- White core flash ---
            int coreR = (int)(14 * progress);
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.9f));
            g.setColor(Color.WHITE);
            g.fillOval(cx - coreR, cy - coreR, coreR * 2, coreR * 2);

            // --- Sparkle lines radiating outward ---
            g.setStroke(new BasicStroke(2f));
            int sparkCount = 6;
            for (int i = 0; i < sparkCount; i++) {
                double angle = baseAngle + i * (2 * Math.PI / sparkCount);
                int x1 = cx + (int)(Math.cos(angle) * (ringR - 8));
                int y1 = cy + (int)(Math.sin(angle) * (ringR - 8));
                int x2 = cx + (int)(Math.cos(angle) * (ringR + 14));
                int y2 = cy + (int)(Math.sin(angle) * (ringR + 14));
                float sa = alpha * (0.6f + (float)Math.sin(i * 1.3) * 0.4f);
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(sa, 1f)));
                g.setColor(Color.WHITE);
                g.drawLine(x1, y1, x2, y2);
            }

            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
            g.setStroke(new BasicStroke(1f));
        }

        g.dispose();
    }

    private void drawSprite(Graphics2D g, int dx, int dy) {
        if (spriteSheet != null) {
            // player.png is 500x500, a single character image — draw it centered on hitbox
            // Draw slightly larger than hitbox so the character looks natural
            int drawW = width + 20; // a bit wider for the hair/details
            int drawH = height + 30; // a bit taller for the hair buns
            int offsetX = -(drawW - width) / 2; // center horizontally
            int offsetY = -(drawH - height); // align feet to bottom of hitbox
            g.drawImage(spriteSheet, dx + offsetX, dy + offsetY, drawW, drawH, null);
            return;
        }
        // Fallback drawing
        g.setColor(getEmotionColor());
        g.fillRoundRect(dx + 5, dy, width - 10, height - 15, 20, 20);
        g.setColor(Color.WHITE);
        g.fillOval(dx + 10, dy + 8, 12, 12);
        g.fillOval(dx + width - 22, dy + 8, 12, 12);
        g.setColor(Color.BLACK);
        g.fillOval(dx + 13, dy + 10, 6, 6);
        g.fillOval(dx + width - 19, dy + 10, 6, 6);
        // Hair buns
        g.setColor(new Color(255, 220, 50));
        g.fillOval(dx, dy - 8, 18, 18);
        g.fillOval(dx + width - 18, dy - 8, 18, 18);
    }

    private Color getEmotionColor() {
        return switch (emotion) {
            case HAPPY -> new Color(255, 180, 200);
            case ANGRY -> new Color(255, 100, 80);
            case SAD -> new Color(150, 180, 230);
        };
    }

    public boolean isOnGround() {
        return onGround;
    }

    public void setOnGround(boolean b) {
        onGround = b;
    }

    public int getVelY() {
        return velY;
    }

    public void setVelY(int v) {
        velY = v;
    }

    @Override
    public void onCollision(GameObject other) {
        if (other instanceof Enemy && !isInvincible()) {
            loseLife();
        }
    }
}

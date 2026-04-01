package dreamfragment;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.util.*;
import java.util.List;

public class GamePanel extends JPanel implements Runnable, KeyListener, MouseListener {

    public enum GameState { MENU, PLAYING, PAUSED, LEVEL_CLEAR, GAME_OVER, WIN }

    private static final int WIDTH  = 800;
    private static final int HEIGHT = 600;
    private static final int FPS    = 60;

    private Thread    gameThread;
    private volatile boolean running;

    private Player    player;
    private Level     level;
    private Camera    camera;
    private GameState state;
    private int currentLevel = 1;

    private boolean[] keys = new boolean[256];

    private BufferedImage bgImg;  // gameplay background
    private List<Particle> particles = new ArrayList<>();

    // Level clear auto-advance
    private int levelClearTick = 0;
    private static final int LEVEL_CLEAR_WAIT = 150;

    private Font pixelFont, bigFont;
    private int hoveredBtn = -1;
    private Rectangle[] menuBtns    = new Rectangle[3];
    private Rectangle   btnPlayAgain = new Rectangle();
    private Rectangle   btnExit      = new Rectangle();

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(220,235,255));
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) { updateHover(e.getX(), e.getY()); }
        });
        loadResources();
        initFonts();
        for (int i=0; i<3; i++) menuBtns[i] = new Rectangle(WIDTH/2-130, 275+i*68, 260, 52);
        state = GameState.MENU;
    }

    private void updateHover(int mx, int my) {
        hoveredBtn = -1;
        if (state==GameState.MENU)
            for (int i=0;i<menuBtns.length;i++) if (menuBtns[i].contains(mx,my)) hoveredBtn=i;
    }

    private void loadResources() {
        try { bgImg = ImageIO.read(new File("assets/backg.png")); }
        catch (Exception ignored) {}
    }

    private void initFonts() {
        try { pixelFont = Font.createFont(Font.TRUETYPE_FONT, new File("assets/pixel_font.ttf")).deriveFont(16f); }
        catch (Exception e) { pixelFont = new Font("Monospaced", Font.BOLD, 16); }
        bigFont = pixelFont.deriveFont(34f);
    }

    // ─── Game lifecycle ────────────────────────────────────────────────

    public void startGame() {
        currentLevel = 1;
        loadLevel(1);
        state = GameState.PLAYING;
        if (gameThread==null || !gameThread.isAlive()) {
            gameThread = new Thread(this);
            running = true;
            gameThread.start();
        }
    }

    private void loadLevel(int n) {
        level  = new Level(n);
        player = new Player(level.getPlayerStartX(), level.getPlayerStartY());
        camera = new Camera(WIDTH, HEIGHT, level.getWorldWidth(), 600);
        particles.clear();
        levelClearTick = 0;
    }

    private void goNextLevel() {
        currentLevel++;
        if (currentLevel > 2) { state = GameState.WIN; }
        else { loadLevel(currentLevel); state = GameState.PLAYING; }
    }

    // ─── Loop ─────────────────────────────────────────────────────────

    @Override public void run() {
        long last = System.nanoTime();
        double ns = 1_000_000_000.0/FPS, delta=0;
        while (running) {
            long now = System.nanoTime();
            delta += (now-last)/ns; last=now;
            if (delta>=1) { tick(); repaint(); delta--; }
            try { Thread.sleep(1); } catch (InterruptedException ignored) {}
        }
    }

    private void tick() {
        if (state==GameState.PLAYING)     updateGame();
        if (state==GameState.LEVEL_CLEAR) {
            levelClearTick++;
            if (levelClearTick>=LEVEL_CLEAR_WAIT) goNextLevel();
        }
    }

    private void updateGame() {
        if      (keys[KeyEvent.VK_LEFT]  || keys[KeyEvent.VK_A]) player.moveLeft();
        else if (keys[KeyEvent.VK_RIGHT] || keys[KeyEvent.VK_D]) player.moveRight();
        else    player.stopX();
        if (keys[KeyEvent.VK_SPACE]||keys[KeyEvent.VK_UP]||keys[KeyEvent.VK_W]) player.jump();
        if (keys[KeyEvent.VK_Z]||keys[KeyEvent.VK_J]) player.attack();
        if (keys[KeyEvent.VK_1]) player.setEmotion(EmotionType.HAPPY);
        if (keys[KeyEvent.VK_2]) player.setEmotion(EmotionType.ANGRY);
        if (keys[KeyEvent.VK_3]) player.setEmotion(EmotionType.SAD);

        player.move();

        player.setOnGround(false);
        for (Platform p : level.getPlatforms()) {
            Rectangle pb = player.getBounds();
            Rectangle plb = p.getBounds();
            if (!pb.intersects(plb)) continue;

            int ob = pb.y + pb.height - plb.y;
            int ot = plb.y + plb.height - pb.y;
            int ol = pb.x + pb.width - plb.x;
            int or2 = plb.x + plb.width - pb.x;

            int mn = Math.min(Math.min(ob, ot), Math.min(ol, or2));
            if (mn == ob && player.getVelY() >= 0) {
                player.setY(plb.y - player.getHeight());
                player.setVelY(0);
                player.setOnGround(true);
            } else if (mn == ot && player.getVelY() < 0) {
                player.setY(plb.y + plb.height);
                player.setVelY(0);
            } else if (mn == ol) {
                player.setX(plb.x - player.getWidth());
            } else if (mn == or2) {
                player.setX(plb.x + plb.width);
            }
        }

        if (player.getX()<0) player.setX(0);
        if (player.getX()>level.getWorldWidth()-player.getWidth()) player.setX(level.getWorldWidth()-player.getWidth());
        if (player.getY()>640) {
            if (!player.isInvincible()) player.loseLife();
            player.setX(level.getPlayerStartX()); player.setY(level.getPlayerStartY()); player.setVelY(0);
        }

        for (Enemy e : level.getEnemies()) {
            if (!e.isActive()) continue;
            e.update();
            if (player.isAttacking() && player.getAttackBounds().intersects(e.getBounds())) {
                e.takeDamage(player.getAttackDamage());
                spawnParticles(e.getX()+e.getWidth()/2, e.getY(), new Color(255,100,50), 6);
            }
            if (player.getBounds().intersects(e.getBounds()) && !player.isInvincible()) {
                player.onCollision(e);
                spawnParticles(player.getX()+player.getWidth()/2, player.getY(), new Color(255,80,80), 8);
            }
        }

        for (Item item : level.getItems()) {
            if (!item.isActive()) continue;
            item.update();
            if (player.getBounds().intersects(item.getBounds())) {
                item.onCollision(player);
                spawnParticles(item.getX()+item.getWidth()/2, item.getY(), new Color(255,220,50), 5);
            }
        }

        Portal portal = level.getPortal();
        portal.checkActivation(player.getFragments());
        portal.update();
        if (portal.isActivated() && player.getBounds().intersects(portal.getBounds())) {
            state=GameState.LEVEL_CLEAR; levelClearTick=0;
        }
        if (!player.isActive()||player.getLives()<=0) state=GameState.GAME_OVER;

        camera.follow(player.getX(), player.getY());
        particles.removeIf(p->!p.isAlive());
        particles.forEach(Particle::update);
        player.update();
    }

    private void spawnParticles(int x, int y, Color c, int n) {
        for (int i=0;i<n;i++) particles.add(new Particle(x,y,c));
    }

    // ─── Render ────────────────────────────────────────────────────────

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D)g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        switch (state) {
            case MENU        -> drawMenu(g2d);
            case PLAYING     -> drawGame(g2d);
            case PAUSED      -> { drawGame(g2d); drawPause(g2d); }
            case LEVEL_CLEAR -> { drawGame(g2d); drawLevelClear(g2d); }
            case GAME_OVER   -> drawGameOver(g2d);
            case WIN         -> drawWin(g2d);
        }
    }

    private void drawBackground(Graphics2D g2d) {
        if (bgImg != null) {
            // Draw background with subtle parallax (0.2x) so it scrolls slower than world
            int camX  = camera.getX();
            int imgW  = bgImg.getWidth();
            int imgH  = bgImg.getHeight();
            // Calculate parallax offset, tiling horizontally
            int offsetX = (int)(camX * 0.2) % imgW;
            // Draw twice to cover seam when tiling
            int drawY = 0;
            int drawH = HEIGHT;
            int drawW = (int)((float)imgW / imgH * drawH); // scale to fill height
            // Tile as many times as needed
            for (int tx = -offsetX; tx < WIDTH + drawW; tx += drawW) {
                g2d.drawImage(bgImg, tx, drawY, drawW, drawH, null);
            }
        } else {
            // Fallback: sky gradient
            g2d.setPaint(new GradientPaint(0, 0, level.getBgColor1(), 0, HEIGHT, level.getBgColor2()));
            g2d.fillRect(0, 0, WIDTH, HEIGHT);
        }
    }

    private void drawGame(Graphics2D g2d) {
        drawBackground(g2d);
        g2d.translate(-camera.getX(), 0);

        // Draw deco lollipops (behind platforms)
        for (Lollipop l : level.getDecoLollipops()) l.draw(g2d);

        for (Platform p  : level.getPlatforms()) p.draw(g2d);
        level.getPortal().draw(g2d);
        for (Item item   : level.getItems())    if (item.isActive()) item.draw(g2d);
        for (Enemy e     : level.getEnemies())  if (e.isActive())    e.draw(g2d);
        player.draw(g2d);
        for (Particle p  : particles) p.draw(g2d);

        g2d.translate(camera.getX(), 0);
        drawHUD(g2d);
    }

    private void drawHUD(Graphics2D g2d) {
        // Redraw HUD with clear layout to avoid overlap

        // 1. TOP LEFT: HP + Fragments
        g2d.setColor(new Color(0, 0, 0, 100));
        g2d.fillRoundRect(10, 10, 160, 70, 15, 15);
        g2d.setColor(new Color(255, 255, 255, 50));
        g2d.drawRoundRect(10, 10, 160, 70, 15, 15);

        for (int i = 0; i < 3; i++) {
            drawPixelHeart(g2d, 20 + i * 35, 20, i < player.getLives());
        }

        g2d.setFont(pixelFont.deriveFont(14f));
        g2d.setColor(new Color(255, 220, 50));
        g2d.drawString("FRAG: " + player.getFragments() + "/" + level.getRequiredFragments(), 20, 70);

        // 2. TOP RIGHT: Score + Emotion
        g2d.setColor(new Color(0, 0, 0, 100));
        g2d.fillRoundRect(WIDTH - 210, 10, 200, 70, 15, 15);
        g2d.setColor(new Color(255, 255, 255, 50));
        g2d.drawRoundRect(WIDTH - 210, 10, 200, 70, 15, 15);

        g2d.setColor(Color.WHITE);
        g2d.setFont(pixelFont.deriveFont(14f));
        g2d.drawString("SCORE: " + player.getScore(), WIDTH - 195, 35);

        String em = switch (player.getEmotion()) {
            case HAPPY -> "HAPPY [1]";
            case ANGRY -> "ANGRY [2]";
            case SAD   -> "SAD [3]";
        };
        Color ec = switch (player.getEmotion()) {
            case HAPPY -> new Color(255, 180, 210);
            case ANGRY -> new Color(255, 120, 80);
            case SAD   -> new Color(150, 185, 235);
        };
        g2d.setColor(ec);
        g2d.drawString(em, WIDTH - 195, 65);

        // 3. TOP CENTER: Level Name
        g2d.setColor(new Color(255, 255, 255, 120));
        g2d.fillRoundRect(WIDTH / 2 - 100, 10, 200, 30, 10, 10);
        g2d.setFont(pixelFont.deriveFont(12f));
        g2d.setColor(new Color(80, 50, 120));
        drawCentered(g2d, "LV" + currentLevel + ": " + level.getLevelName(), 30);

        // 4. BOTTOM HINT
        g2d.setColor(new Color(0, 0, 0, 90));
        g2d.fillRect(0, HEIGHT - 22, WIDTH, 22);
        g2d.setColor(new Color(255, 255, 255, 180));
        g2d.setFont(pixelFont.deriveFont(11f));
        g2d.drawString("Arrow/WASD=Move  SPACE=Jump  Z=Attack  1/2/3=Emotion  P=Pause", 10, HEIGHT - 7);

        // 5. PORTAL STATUS
        Portal portal = level.getPortal();
        if (!portal.isActivated()) {
            int need = level.getRequiredFragments() - player.getFragments();
            if (need > 0) {
                g2d.setColor(new Color(255, 220, 50, 210));
                g2d.setFont(pixelFont.deriveFont(13f));
                drawCentered(g2d, "Collect " + need + " more Fragments to open portal", HEIGHT - 29);
            }
        } else {
            g2d.setColor(new Color(200, 160, 255, 220));
            g2d.setFont(pixelFont.deriveFont(13f));
            drawCentered(g2d, "Portal is open! Go to the portal!", HEIGHT - 29);
        }
    }

    private void drawPixelHeart(Graphics2D g, int x, int y, boolean filled) {
        if (filled) {
            g.setColor(new Color(255, 50, 80));
            g.fillOval(x, y, 14, 14);
            g.fillOval(x + 12, y, 14, 14);
            g.fillPolygon(new int[]{x, x + 13, x + 26}, new int[]{y + 8, y + 24, y + 8}, 3);
            g.setColor(new Color(255, 255, 255, 100));
            g.fillOval(x + 3, y + 3, 5, 5);
        } else {
            g.setColor(new Color(80, 60, 70, 150));
            g.fillOval(x, y, 14, 14);
            g.fillOval(x + 12, y, 14, 14);
            g.fillPolygon(new int[]{x, x + 13, x + 26}, new int[]{y + 8, y + 24, y + 8}, 3);
        }
    }

    // ─── Screens ──────────────────────────────────────────────────────

    private void drawMenu(Graphics2D g2d) {
        g2d.setPaint(new GradientPaint(0,0,new Color(255,205,235),0,HEIGHT,new Color(195,175,255)));
        g2d.fillRect(0,0,WIDTH,HEIGHT);
        long t=System.currentTimeMillis();
        g2d.setColor(new Color(255,255,255,140));
        for (int i=0;i<24;i++) g2d.fillOval((int)((i*137+t/30)%WIDTH),(int)((i*97+t/50)%HEIGHT),6,6);

        // Title card
        g2d.setColor(new Color(255,255,255,185));
        g2d.fillRoundRect(WIDTH/2-270,65,540,155,30,30);
        g2d.setColor(new Color(180,100,210)); g2d.setStroke(new BasicStroke(3));
        g2d.drawRoundRect(WIDTH/2-270,65,540,155,30,30);
        g2d.setFont(bigFont.deriveFont(40f));
        drawShadow(g2d,"DREAM FRAGMENT",WIDTH/2,138,new Color(215,145,255),new Color(115,55,160));
        g2d.setFont(bigFont.deriveFont(19f));
        drawShadow(g2d,"Emotion Candy World",WIDTH/2,188,new Color(255,175,215),new Color(175,75,135));

        // Buttons
        String[] lbl={"[ NEW DREAM ]","[ HOW TO PLAY ]","[ EXIT ]"};
        Color[]  col={new Color(255,75,135),new Color(90,175,255),new Color(175,175,195)};
        for (int i=0;i<3;i++) {
            Rectangle r=menuBtns[i]; boolean hov=hoveredBtn==i;
            g2d.setColor(hov?new Color(255,255,255,230):new Color(255,255,255,165));
            g2d.fillRoundRect(r.x,r.y,r.width,r.height,20,20);
            if (hov){ g2d.setColor(col[i]); g2d.setStroke(new BasicStroke(2.5f));
                g2d.drawRoundRect(r.x,r.y,r.width,r.height,20,20); }
            g2d.setColor(col[i]); g2d.setFont(pixelFont.deriveFont(17f));
            int sw=g2d.getFontMetrics().stringWidth(lbl[i]);
            g2d.drawString(lbl[i], r.x+r.width/2-sw/2, r.y+r.height/2+6);
        }
        g2d.setColor(new Color(100,80,150,170)); g2d.setFont(pixelFont.deriveFont(11f));
        drawCentered(g2d,"Click or Press ENTER to start",HEIGHT-16);
    }

    private void drawPause(Graphics2D g2d) {
        g2d.setColor(new Color(0,0,0,130)); g2d.fillRect(0,0,WIDTH,HEIGHT);
        g2d.setColor(new Color(255,255,255,200)); g2d.fillRoundRect(WIDTH/2-165,HEIGHT/2-85,330,165,24,24);
        g2d.setColor(new Color(150,80,200)); g2d.setFont(bigFont.deriveFont(30f));
        drawCentered(g2d,"PAUSED",HEIGHT/2-18);
        g2d.setFont(pixelFont.deriveFont(14f)); g2d.setColor(new Color(100,80,150));
        drawCentered(g2d,"Press P or ESC to resume",HEIGHT/2+32);
    }

    private void drawLevelClear(Graphics2D g2d) {
        float a=Math.min(0.65f, levelClearTick/25f);
        g2d.setColor(new Color(255,240,100,(int)(a*220))); g2d.fillRect(0,0,WIDTH,HEIGHT);
        g2d.setColor(new Color(255,255,255,215));
        g2d.fillRoundRect(WIDTH/2-215,HEIGHT/2-115,430,230,30,30);
        g2d.setColor(new Color(255,175,45)); g2d.setStroke(new BasicStroke(3));
        g2d.drawRoundRect(WIDTH/2-215,HEIGHT/2-115,430,230,30,30);
        g2d.setFont(bigFont.deriveFont(36f));
        drawShadow(g2d,"LEVEL CLEAR!",WIDTH/2,HEIGHT/2-48,new Color(255,175,45),new Color(195,95,0));
        g2d.setFont(pixelFont.deriveFont(15f)); g2d.setColor(new Color(100,60,120));
        drawCentered(g2d,"Score: "+(player!=null?player.getScore():0),HEIGHT/2+8);
        // Progress bar
        int bw=300, bx=WIDTH/2-150, by=HEIGHT/2+38;
        float prog=Math.min(1f,(float)levelClearTick/LEVEL_CLEAR_WAIT);
        g2d.setColor(new Color(215,215,215)); g2d.fillRoundRect(bx,by,bw,14,8,8);
        g2d.setColor(new Color(255,175,45));  g2d.fillRoundRect(bx,by,(int)(bw*prog),14,8,8);
        g2d.setColor(new Color(100,60,120)); g2d.setFont(pixelFont.deriveFont(12f));
        drawCentered(g2d,"Loading next level...",HEIGHT/2+76);
    }

    private void drawGameOver(Graphics2D g2d) {
        g2d.setPaint(new GradientPaint(0,0,new Color(75,25,55),0,HEIGHT,new Color(25,15,55)));
        g2d.fillRect(0,0,WIDTH,HEIGHT);
        g2d.setColor(new Color(255,255,255,200));
        g2d.fillRoundRect(WIDTH/2-230,HEIGHT/2-145,460,290,30,30);
        g2d.setFont(bigFont.deriveFont(40f));
        drawShadow(g2d,"GAME OVER",WIDTH/2,HEIGHT/2-68,new Color(255,75,100),new Color(145,15,35));
        g2d.setFont(pixelFont.deriveFont(15f)); g2d.setColor(new Color(100,60,100));
        drawCentered(g2d,"Final Score: "+(player!=null?player.getScore():0),HEIGHT/2-10);
        btnPlayAgain.setBounds(WIDTH/2-190,HEIGHT/2+30,170,50);
        btnExit.setBounds(WIDTH/2+20,HEIGHT/2+30,170,50);
        drawBtn(g2d,btnPlayAgain,"[ PLAY AGAIN ]",new Color(255,95,135));
        drawBtn(g2d,btnExit,"[ EXIT ]",new Color(155,135,195));
        g2d.setFont(pixelFont.deriveFont(11f)); g2d.setColor(new Color(145,95,145));
        drawCentered(g2d,"Click buttons  |  R = play again  |  ESC = exit",HEIGHT/2+105);
    }

    private void drawWin(Graphics2D g2d) {
        g2d.setPaint(new GradientPaint(0,0,new Color(195,145,255),0,HEIGHT,new Color(255,195,225)));
        g2d.fillRect(0,0,WIDTH,HEIGHT);
        long t=System.currentTimeMillis();
        g2d.setColor(new Color(255,255,200,155));
        for (int i=0;i<30;i++) g2d.fillOval((int)((i*97+t/20)%WIDTH),(int)((i*137+t/35)%HEIGHT),8,8);
        g2d.setColor(new Color(255,255,255,200));
        g2d.fillRoundRect(WIDTH/2-250,HEIGHT/2-165,500,330,30,30);
        g2d.setFont(bigFont.deriveFont(42f));
        drawShadow(g2d,"YOU WIN!",WIDTH/2,HEIGHT/2-92,new Color(255,195,45),new Color(195,95,0));
        g2d.setFont(bigFont.deriveFont(18f));
        drawShadow(g2d,"Dream Fragment Complete!",WIDTH/2,HEIGHT/2-52,new Color(175,95,215),new Color(95,35,135));
        g2d.setFont(pixelFont.deriveFont(15f)); g2d.setColor(new Color(100,60,120));
        drawCentered(g2d,"Final Score: "+(player!=null?player.getScore():0),HEIGHT/2-5);
        drawCentered(g2d,"All Levels Cleared! Congratulations!",HEIGHT/2+25);
        btnPlayAgain.setBounds(WIDTH/2-190,HEIGHT/2+60,170,50);
        btnExit.setBounds(WIDTH/2+20,HEIGHT/2+60,170,50);
        drawBtn(g2d,btnPlayAgain,"[ PLAY AGAIN ]",new Color(255,145,75));
        drawBtn(g2d,btnExit,"[ EXIT ]",new Color(155,135,195));
        g2d.setFont(pixelFont.deriveFont(11f)); g2d.setColor(new Color(145,95,145));
        drawCentered(g2d,"Click buttons  |  R = play again  |  ESC = exit",HEIGHT/2+138);
    }

    // ─── Helpers ───────────────────────────────────────────────────────

    private void drawBtn(Graphics2D g, Rectangle r, String label, Color c) {
        g.setColor(c); g.fillRoundRect(r.x,r.y,r.width,r.height,18,18);
        g.setColor(Color.WHITE); g.setFont(pixelFont.deriveFont(14f));
        int sw=g.getFontMetrics().stringWidth(label);
        g.drawString(label, r.x+r.width/2-sw/2, r.y+r.height/2+5);
    }

    private void drawShadow(Graphics2D g, String txt, int cx, int y, Color main, Color shadow) {
        int sw=g.getFontMetrics().stringWidth(txt);
        g.setColor(shadow); g.drawString(txt,cx-sw/2+3,y+3);
        g.setColor(main);   g.drawString(txt,cx-sw/2,y);
    }

    private void drawCentered(Graphics2D g, String txt, int y) {
        int sw=g.getFontMetrics().stringWidth(txt); g.drawString(txt,WIDTH/2-sw/2,y);
    }

    // ─── Input ─────────────────────────────────────────────────────────

    @Override public void keyPressed(KeyEvent e) {
        int k=e.getKeyCode(); if(k<256) keys[k]=true;
        switch(state){
            case MENU      -> { if(k==KeyEvent.VK_ENTER||k==KeyEvent.VK_SPACE) startGame();
                if(k==KeyEvent.VK_ESCAPE) System.exit(0); }
            case PLAYING   -> { if(k==KeyEvent.VK_P||k==KeyEvent.VK_ESCAPE) state=GameState.PAUSED; }
            case PAUSED    -> { if(k==KeyEvent.VK_P||k==KeyEvent.VK_ESCAPE) state=GameState.PLAYING; }
            case GAME_OVER, WIN -> { if(k==KeyEvent.VK_R){currentLevel=1;loadLevel(1);state=GameState.PLAYING;}
                if(k==KeyEvent.VK_ESCAPE) System.exit(0); }
            default -> {} // LEVEL_CLEAR — no key action needed
        }
    }

    @Override public void keyReleased(KeyEvent e){ int k=e.getKeyCode(); if(k<256) keys[k]=false; }
    @Override public void keyTyped(KeyEvent e){}

    @Override public void mouseClicked(MouseEvent e) {
        int mx=e.getX(), my=e.getY();
        switch(state){
            case MENU ->{ if(menuBtns[0].contains(mx,my)) startGame();
                if(menuBtns[2].contains(mx,my)) System.exit(0); }
            case GAME_OVER,WIN ->{
                if(btnPlayAgain.contains(mx,my)){currentLevel=1;loadLevel(1);state=GameState.PLAYING;}
                if(btnExit.contains(mx,my)) System.exit(0);
            }
            default -> {} // Other states (PLAYING, PAUSED, LEVEL_CLEAR) handle no clicks or handled via keys
        }
    }

    @Override public void mousePressed(MouseEvent e){}
    @Override public void mouseReleased(MouseEvent e){}
    @Override public void mouseEntered(MouseEvent e){}
    @Override public void mouseExited(MouseEvent e){}

    public void stopGame(){ running=false; }
}

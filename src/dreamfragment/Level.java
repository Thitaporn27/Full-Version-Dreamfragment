package dreamfragment;
// แก้ไขตรงนี้: ระบุคลาสที่ใช้จาก java.util ให้ชัดเจน
import java.util.List;
import java.util.ArrayList;

// แก้ไขตรงนี้: ระบุคลาสที่ใช้จาก java.awt ให้ชัดเจน (เพื่อไม่ให้ List ชนกัน)
import java.awt.Color;

public class Level {

    private int levelNumber, worldWidth, requiredFragments;
    private List<Platform> platforms = new ArrayList<>();
    private List<Enemy>    enemies   = new ArrayList<>();
    private List<Item>     items     = new ArrayList<>();
    private Portal         portal;
    private Color bgColor1, bgColor2;
    private String levelName;

    // Lollipop decorations (drawn on top of platforms, not collidable)
    private List<Lollipop> decoLollipops = new ArrayList<>();

    public Level(int n) { levelNumber=n; buildLevel(); }

    private void buildLevel() {
        if (levelNumber==1) buildLevel1(); else buildLevel2();
    }

    // ─── LEVEL 1: Candy Dream Land ─────────────────────────────────────
    private void buildLevel1() {
        levelName="Candy Dream Land";
        worldWidth=3200;
        requiredFragments=3;
        bgColor1=new Color(220,235,255);
        bgColor2=new Color(200,220,255);

        int groundY = 530;

        // Ground: use tiles.png (GROUND type loops the tile strip)
        platforms.add(new Platform(0, groundY, 3200, 36, Platform.TileType.GROUND));

        // Floating platforms: use platflom.png (COOKIE type)
        int[][] fp = {
                {220,  430, 130, 32}, {430,  370, 110, 32}, {620,  420, 120, 32},
                {800,  340, 110, 32}, {960,  400, 130, 32}, {1120, 310, 110, 32},
                {1300, 390, 120, 32}, {1480, 300, 110, 32}, {1640, 360, 130, 32},
                {1820, 280, 110, 32}, {2000, 350, 120, 32}, {2180, 270, 110, 32},
                {2360, 360, 130, 32}, {2540, 290, 110, 32}, {2720, 370, 120, 32},
                {2900, 290, 110, 32},
        };
        for (int[] p : fp) platforms.add(new Platform(p[0],p[1],p[2],p[3],Platform.TileType.COOKIE));

        platforms.add(new Platform(700,  460, 100, 32, Platform.TileType.COOKIE));
        platforms.add(new Platform(1400, 440, 100, 32, Platform.TileType.COOKIE));
        platforms.add(new Platform(2100, 420, 100, 32, Platform.TileType.COOKIE));

        // Lollipop decorations
        int[] loliX = {50,120,190,340,420,700,850,1050,1200,1500,1700,1900,2100,2300,2500,2700,2900};
        for (int i=0; i<loliX.length; i++) decoLollipops.add(new Lollipop(loliX[i], groundY-38, i%5));

        // Enemies — Y = groundY - enemy.height so they stand on the ground
        int SM_H = 56; // StrawberryMonster hitbox height
        int JS_H = 52; // JellySlime hitbox height
        enemies.add(new StrawberryMonster(490,  groundY - SM_H));
        enemies.add(new JellySlime(       820,  groundY - JS_H));
        enemies.add(new StrawberryMonster(1150, groundY - SM_H));
        enemies.add(new JellySlime(       1650, groundY - JS_H));
        enemies.add(new StrawberryMonster(2010, 318));   // on floating platform (y=310, h=32 → top=310)
        enemies.add(new JellySlime(       2400, groundY - JS_H));
        enemies.add(new StrawberryMonster(2780, groundY - SM_H));

        // Fragments (3)
        items.add(new Fragment(810,  295, 0));
        items.add(new Fragment(1490, 255, 1));
        items.add(new Fragment(2190, 225, 2));

        // Cookies
        int[] cx = {300,450,600,750,900,1100,1350,1600,1800,2000,2200,2400,2600,2800};
        for (int c : cx) items.add(new CookieItem(c, groundY-30));

        // Lollipop items
        items.add(new Lollipop(625,  384, 0));
        items.add(new Lollipop(1485, 264, 2));
        items.add(new Lollipop(2545, 254, 1));

        // Portal — sits ON the ground: y = groundY - portalHeight (150)
        portal = new Portal(3060, groundY - 150, requiredFragments);
    }

    // ─── LEVEL 2: Sweet Dream Castle ────────────────────────────────────
    private void buildLevel2() {
        levelName="Sweet Dream Castle";
        worldWidth=3600;
        requiredFragments=4;
        bgColor1=new Color(230,215,255);
        bgColor2=new Color(210,195,255);

        int groundY = 530;

        // Ground: use tiles.png (GROUND type loops the tile strip)
        platforms.add(new Platform(0, groundY, 3600, 36, Platform.TileType.GROUND));

        int[][] fp = {
                {150,  450, 110, 32},{300,  370, 110, 32},{470,  290, 110, 32},
                {640,  370, 110, 32},{800,  290, 120, 32},{960,  210, 110, 32},
                {1120, 310, 120, 32},{1290, 430, 110, 32},{1460, 330, 110, 32},
                {1630, 230, 120, 32},{1800, 350, 110, 32},{1970, 250, 120, 32},
                {2140, 370, 110, 32},{2310, 270, 110, 32},{2480, 390, 120, 32},
                {2650, 290, 110, 32},{2820, 210, 120, 32},{2990, 330, 110, 32},
                {3160, 250, 120, 32},{3330, 370, 110, 32},
        };
        for (int[] p : fp) platforms.add(new Platform(p[0],p[1],p[2],p[3],Platform.TileType.COOKIE));

        int[] loliX={60,140,220,380,500,680,820,1000,1200,1400,1600,1800,2000,2200,2400,2700,2900,3100,3300};
        for (int i=0;i<loliX.length;i++) decoLollipops.add(new Lollipop(loliX[i], groundY-38, i%5));

        // Enemies — Y = groundY - enemy.height so they stand on the ground
        int SM_H = 56; // StrawberryMonster hitbox height
        int JS_H = 52; // JellySlime hitbox height
        enemies.add(new StrawberryMonster(400,  groundY - SM_H));
        enemies.add(new JellySlime(       660,  groundY - JS_H));
        enemies.add(new StrawberryMonster(920,  groundY - SM_H));
        enemies.add(new JellySlime(       1150, 320 - JS_H));    // on floating platform y=310
        enemies.add(new StrawberryMonster(1470, groundY - SM_H));
        enemies.add(new JellySlime(       1710, 230 - JS_H));    // on floating platform y=230
        enemies.add(new StrawberryMonster(2000, groundY - SM_H));
        enemies.add(new JellySlime(       2260, 280 - JS_H));    // on floating platform y=270
        enemies.add(new StrawberryMonster(2560, groundY - SM_H));
        enemies.add(new JellySlime(       2840, groundY - JS_H));
        enemies.add(new StrawberryMonster(3120, groundY - SM_H));

        // Fragments (4)
        items.add(new Fragment(480,  248, 0));
        items.add(new Fragment(970,  168, 1));
        items.add(new Fragment(1640, 188, 2));
        items.add(new Fragment(2830, 168, 0));

        // Cookies
        int[] cx = {200,350,550,720,870,1050,1300,1500,1660,1870,2060,2200,2410,2680,2920,3050,3220,3400};
        for (int c : cx) items.add(new CookieItem(c, groundY-30));

        // Lollipop items
        items.add(new Lollipop(475,  252, 0));
        items.add(new Lollipop(1130, 272, 1));
        items.add(new Lollipop(2150, 332, 2));
        items.add(new Lollipop(3000, 292, 0));

        // Portal — sits ON the ground: y = groundY - portalHeight (150)
        portal = new Portal(3490, groundY - 150, requiredFragments);
    }

    // ─── Getters ────────────────────────────────────────────────────────
    public int getLevelNumber()             { return levelNumber; }
    public int getWorldWidth()              { return worldWidth; }
    public List<Platform> getPlatforms()    { return platforms; }
    public List<Enemy>    getEnemies()      { return enemies; }
    public List<Item>     getItems()        { return items; }
    public Portal         getPortal()       { return portal; }
    public int getRequiredFragments()       { return requiredFragments; }
    public Color getBgColor1()              { return bgColor1; }
    public Color getBgColor2()              { return bgColor2; }
    public String getLevelName()            { return levelName; }
    public List<Lollipop> getDecoLollipops(){ return decoLollipops; }
    public int getPlayerStartX()            { return 100; }
    public int getPlayerStartY()            { return 400; } // Better spawn height to avoid jitter
}

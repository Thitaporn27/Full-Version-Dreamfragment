package dreamfragment;
// Emotion System - แต่ละอารมณ์ส่งผลต่อ stats ต่างกัน
public enum EmotionType {
    HAPPY(1.0f, 1.5f, 1.0f),   // speed normal, jump high, attack normal
    ANGRY(1.3f, 1.0f, 2.0f),   // speed fast, jump normal, attack strong
    SAD(0.7f, 0.8f, 0.5f);     // speed slow, jump low, attack weak

    private final float speedMultiplier;
    private final float jumpMultiplier;
    private final float attackMultiplier;

    EmotionType(float speed, float jump, float attack) {
        this.speedMultiplier = speed;
        this.jumpMultiplier  = jump;
        this.attackMultiplier = attack;
    }

    public float getSpeedMultiplier()  { return speedMultiplier; }
    public float getJumpMultiplier()   { return jumpMultiplier; }
    public float getAttackMultiplier() { return attackMultiplier; }
}

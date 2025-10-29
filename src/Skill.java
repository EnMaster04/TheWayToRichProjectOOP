public interface Skill {
    default boolean canBypassObstacle(int currentScore) { return false; }
    default boolean onHit(Player p) { return false; } // true = die
    default double baseScoreMultiplier() { return 1.0; }
}

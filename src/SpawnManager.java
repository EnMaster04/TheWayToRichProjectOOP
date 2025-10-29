import java.util.Random;

public class SpawnManager implements Runnable {
    private final GamePanel gp;
    private final Random rnd = new Random();

    // loaction fill background
    private double groundCursorX = GamePanel.W + 1;
    private double cameraX = 0.0; 
    private long lastUpdateNanos = System.nanoTime();

    public SpawnManager(GamePanel gp) {
        this.gp = gp;
    }

    @Override
    public void run() {
        try {
            while (true) { // on play game untill clear game
                
                //update CameraX
                long now = System.nanoTime();
                double dt = (now - lastUpdateNanos) / 1_000_000_000.0;
                lastUpdateNanos = now;
                cameraX += gp.getWorldSpeed() * dt * 3000.0;
                
                // fill ground  if score = 500 / game over endfill gorund
                fillGround();

                // spawn delay 0.6-1.3s
                Thread.sleep(600 + rnd.nextInt(700));

                int score = gp.getScore().getScore();
                int baseY = GamePanel.GROUND_Y;

                // 1) Obstacle  2) coins/gold  3) items  4) air ground
                int pick = rnd.nextInt(100);

                if (pick < 40) { //Obstacle 40%
                    // ===== Obstacle: size height 50–80% of character, weight = weight of character =====
                    Player p = gp.getPlayer();
                    double pw = p.w;
                    double ph = p.h;
                    
                    double minH = 0.50 * ph;
                    double maxH = 0.80 * ph;
                    double oh = minH + rnd.nextDouble() * (maxH - minH);
                    
                    double ow = pw;
                    double ox = GamePanel.W + 40;
                    double oy = GamePanel.GROUND_Y - oh;    
                    gp.addObject(new Obstacle(ox, oy, ow, oh));

                } else if (pick < 75) {
                    // Coin/Gold 35%
                    int n = 2 + rnd.nextInt(4);
                    for (int i = 0; i < n; i++) {
                        boolean gold = rnd.nextBoolean();
                        int yy = baseY - (60 + rnd.nextInt(120));
                        if (gold) gp.addObject(new Gold(GamePanel.W + 60 + i * 30, yy));
                        else gp.addObject(new Coin(GamePanel.W + 60 + i * 30, yy));
                    }

                } else if (pick < 85) {
                    // Item (x2 score / immortal)10%
                    boolean inv = rnd.nextBoolean();
                    int yy = baseY - (80 + rnd.nextInt(120));
                    if (inv) gp.addObject(new ItemInvincible(GamePanel.W + 80, yy));
                    else gp.addObject(new ItemDoubleScore(GamePanel.W + 80, yy));

                } else {
                    // air ground 15%
                    int yy = baseY - (120 + rnd.nextInt(120));
                    gp.addObject(new Platform(GamePanel.W + 80, yy, 120 + rnd.nextInt(120), 16, true));
                }
            }
        } catch (InterruptedException e) {
            // stop
        }
   
    }
    private void fillGround() {
        if (gp.isGameOver() || gp.getScore().getScore() >= 500) return;

        final double buffer = 20000; 
        double targetWorldX = cameraX + GamePanel.W + buffer;

        while (groundCursorX < targetWorldX) {
            int segW = 240 + rnd.nextInt(120);
            gp.addObject(new Platform(groundCursorX, GamePanel.GROUND_Y, segW, 24, false));
            groundCursorX += segW;
        }
    }
    
}
    

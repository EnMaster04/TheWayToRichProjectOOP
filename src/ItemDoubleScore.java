import java.awt.*;

public class ItemDoubleScore extends GameObject implements Collectible {
    public ItemDoubleScore(double x, double y) { super(x, y, 20, 20); }
    @Override public void update(GamePanel gp) {}
    @Override public void render(Graphics g) {
        g.setColor(Color.MAGENTA);
        g.fillRect((int)x, (int)y, (int)w, (int)h);
        g.setColor(Color.WHITE);
        g.drawString("2x", (int)x+2, (int)y+15);
    }
    @Override public void onCollect(GamePanel gp, Player p, ScoreManager score) {
        p.addDoubleScore(10000); // 10 วินาที
        score.setDoubleScore(true);
        score.scheduleDoubleScoreOff(10000);
    }
}

import java.awt.*;

public class Coin extends GameObject implements Collectible {
    public Coin(double x, double y) { super(x, y, 16, 16); }
    @Override public void update(GamePanel gp) {}
    @Override public void render(Graphics g) {
        g.setColor(Color.YELLOW);
        g.fillOval((int)x, (int)y, (int)w, (int)h);
    }
    @Override public void onCollect(GamePanel gp, Player p, ScoreManager score) {
        score.add(1, p);
    }
}

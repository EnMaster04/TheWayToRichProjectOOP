import java.awt.*;

public class Gold extends GameObject implements Collectible {
    public Gold(double x, double y) { super(x, y, 18, 18); }
    @Override public void update(GamePanel gp) {}
    @Override public void render(Graphics g) {
        g.setColor(new Color(255, 150, 0));
        g.fillOval((int)x, (int)y, (int)w, (int)h);
        g.setColor(Color.WHITE);
        g.drawOval((int)x, (int)y, (int)w, (int)h);
    }
    @Override public void onCollect(GamePanel gp, Player p, ScoreManager score) {
        score.add(2, p);
    }
}

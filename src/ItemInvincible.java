import java.awt.*;

public class ItemInvincible extends GameObject implements Collectible {
    public ItemInvincible(double x, double y) { super(x, y, 20, 20); }
    @Override public void update(GamePanel gp) {}
    @Override public void render(Graphics g) {
        g.setColor(Color.CYAN);
        g.fillRect((int)x, (int)y, (int)w, (int)h);
        g.setColor(Color.BLACK);
        g.drawString("∞", (int)x+6, (int)y+15);
    }
    @Override public void onCollect(GamePanel gp, Player p, ScoreManager score) {
        p.addInvincible(10000);
    }
}

import java.awt.*;

public class Obstacle extends GameObject {
    private boolean sizedToPlayer = false;

    public Obstacle(double x, double y, double w, double h) { super(x, y, w, h); }

    @Override public void update(GamePanel gp) {
        if (!sizedToPlayer && gp != null) {
            Player p = gp.getPlayer();
            if (p != null) {
                double minH = 0.50 * p.h;
                double maxH = 0.80 * p.h;
                if (this.h <= 0) {
                    this.h = minH + (maxH - minH) * 0.6; 
                }
                this.h = Math.max(minH, Math.min(this.h, maxH));

                this.w = p.w;
                sizedToPlayer = true;
            }
        }
    }

    @Override public void render(Graphics g) {
        g.setColor(Color.RED);
        g.fillRect((int)x, (int)y, (int)w, (int)h);
        g.setColor(Color.WHITE);
        g.drawRect((int)x, (int)y, (int)w, (int)h);
    }
}

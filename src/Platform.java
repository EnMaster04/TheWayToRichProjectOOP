import java.awt.*;

public class Platform extends GameObject {
    private final boolean floating;
    public int y;
    public Platform(double x, double y, double w, double h, boolean floating) {
        super(x, y, w, h);
        this.y = (int)y;
        this.floating = floating;
    }
    @Override public void update(GamePanel gp) {}
    @Override public void render(Graphics g) {
        g.setColor(floating ? new Color(0, 0, 0) : new Color(153, 76, 0));
        g.fillRect((int)x, (int)y, (int)w, (int)h);
    }
}

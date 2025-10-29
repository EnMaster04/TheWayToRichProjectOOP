import java.awt.*;

public abstract class GameObject {
    public double x, y, w, h;
    public GameObject(double x, double y, double w, double h) {
        this.x=x; this.y=y; this.w=w; this.h=h;
    }
    public Rectangle getBounds() { return new Rectangle((int)x, (int)y, (int)w, (int)h); }
    public abstract void update(GamePanel gp);
    public abstract void render(Graphics g);
}

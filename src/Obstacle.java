import java.awt.*;

public class Obstacle extends GameObject {
    private boolean sizedToPlayer = false;

    public Obstacle(double x, double y, double w, double h) { super(x, y, w, h); }

    @Override public void update(GamePanel gp) {
        // ปรับขนาดสิ่งกีดขวางให้สัมพันธ์กับตัวละครทุกครั้งที่อัปเดต (ทำครั้งเดียวก็ได้)
        if (!sizedToPlayer && gp != null) {
            Player p = gp.getPlayer();
            if (p != null) {
                // h = 50–80% ของความสูงตัวละคร (แกน y)
                double minH = 0.50 * p.h;
                double maxH = 0.80 * p.h;
                // ถ้าเดิมตั้ง h มาเป็น 0 ให้สุ่มในช่วง, ถ้ามีค่าอยู่แล้วให้คลิปให้อยู่ในช่วง
                if (this.h <= 0) {
                    this.h = minH + (maxH - minH) * 0.6; // ใช้สัดส่วนคงที่ 60% ถ้าไม่ได้สุ่มที่อื่น
                }
                this.h = Math.max(minH, Math.min(this.h, maxH));

                // w = ความกว้างเท่ากับตัวละคร (แกน x)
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

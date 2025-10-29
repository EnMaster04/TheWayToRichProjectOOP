import java.awt.*;

public class Collision {
    public static boolean rectRect(Rectangle a, Rectangle b) {
        return a.intersects(b);
    }
}

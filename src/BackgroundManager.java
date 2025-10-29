import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import javax.imageio.ImageIO;

public class BackgroundManager {
    // 0-100 Thai, 101-200 Japan, 201-300 China, 301-400 English, 401-500 USA
    private String stage = "Thai map";
    
    private final Map<String, BufferedImage> images = new HashMap<>();
    private BufferedImage current;

    public BackgroundManager() {
        images.put("Thai map",     load("/assets/bg/thai.jpg"));
        images.put("Japan map",    load("/assets/bg/japan.jpg"));
        images.put("China map",    load("/assets/bg/china.jpg"));
        images.put("English map",  load("/assets/bg/eng.jpg"));
        images.put("USA map",      load("/assets/bg/usa.jpg"));

        current = images.get("Thai map");
    }

    private BufferedImage load(String path) {
        try {
            return ImageIO.read(Objects.requireNonNull(
                getClass().getResource(path),
                "Not found: " + path
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return null; 
        }
    }

    public void update(int score) {
        if (score <= 100) stage = "Thai map";
        else if (score <= 200) stage = "Japan map";
        else if (score <= 300) stage = "China map";
        else if (score <= 400) stage = "English map";
        else stage = "USA map";
        
        current = images.get(stage);
    }

    public String getStageName() { return stage; }
    public void reset() {
        stage = "Thai map";
        current = images.get(stage);
    }

    public void render(Graphics g, int w, int h) {
    if (current != null) {
        Graphics2D g2 = (Graphics2D) g;
        Object old = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);

        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(current, 0, 0, w, h, null);

        // คืนค่าเดิมอย่างปลอดภัย
        if (old != null) {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, old);
        } else {
            // หรือจะไม่ตั้งอะไรก็ได้; ถ้าจะตั้ง ให้ใส่ค่า valid เสมอ
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        }
    } else {
        // fallback debug
        g.setColor(new Color(200, 0, 200));
        g.fillRect(0, 0, w, h);
        g.setColor(Color.WHITE);
        g.setFont(g.getFont().deriveFont(Font.BOLD, 18f));
        g.drawString("BG NULL: " + stage, 20, 30);
    }
}
}

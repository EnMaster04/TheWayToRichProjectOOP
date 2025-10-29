import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;

public class Player extends GameObject implements Skill {
    
// === Sprite fields ===
    private BufferedImage sprite;
    private boolean spriteTriedLoad = false;

    private void tryLoadSprite() {
        if (spriteTriedLoad) return;
        spriteTriedLoad = true;
        String file = null;
        if (name != null) {
            switch (name) {
                case "Chishiya": file = "chishiya.png"; break;
                case "Doctor An":
                case "DoctorAn": file = "Ann.png"; break;
                case "Usagi": file = "Usagi.png"; break;
                default: file = null;
            }
        }
        
        String[] candidates = file == null ? new String[]{} : new String[]{
            "/assets/" + file,
            "/" + file,
        };
        for (String path : candidates) {
            try {
                java.net.URL u = getClass().getResource(path);
                if (u != null) { sprite = ImageIO.read(u); break; }
            } catch (IOException ignore) {}
        }
    
        if (sprite == null && file != null) {
            try {
                java.nio.file.Path p = java.nio.file.Paths.get("assets").resolve(file);
                if (java.nio.file.Files.exists(p)) sprite = ImageIO.read(p.toFile());
            } catch (IOException ignore) {}
        }
    }
    
    protected String name;
    public String getName() {
        return name;
    }
    
    // status
    protected double vy = 0;//can not jump
    protected boolean onGround = true;//can jump
    protected boolean crouch = false;

    // status skill
    private boolean invincible = false;//immortal
    private long invincibleUntil = 0;//exp immortal
    private boolean doubleScore = false;//score x2
    private long doubleScoreUntil = 0;//exp score x2

    //  DoctorAn skill
    protected boolean hasRevive = false;

    public Player() {//size character  super (y , x , w_player , h_player)
        super(150, 0, 40, 60);
    }
    

    public void setPosition(double x, double y) { this.x=x; this.y=y; }
    public void setCrouch(boolean c) { crouch = c; this.h = c ? 40 : 60; }

    public void jump() {
        if (onGround) {//stand on ground
            vy = -11.5; //can jump
            onGround = false; //jump 1 and wait true for jump one more
        }
    }

    public void landOn(double topY) {//set status stand on Ground
        y = topY;
        vy = 0;
        onGround = true;
    }

    public void applyGravity() {//when jump make jump
        vy += 0.6;
        y += vy;//position up ny speed from vy
        if (y > GamePanel.GROUND_Y - h) {//out screen go ground
            y = GamePanel.GROUND_Y - h;
            onGround = true;
            vy = 0;
        }
    }

    public Rectangle getBoundsAfterY() {//set hitbox c==true decrease h , c==false default h
        return new Rectangle((int)x, (int)(y+vy), (int)w, (int)h);
    }

    // use item
    public void addInvincible(long ms) {
        invincible = true;
        invincibleUntil = System.currentTimeMillis() + ms;
    }
    public void addDoubleScore(long ms) {
        doubleScore = true;
        doubleScoreUntil = System.currentTimeMillis() + ms;
    }
    public void tickBuffs() {
        long now = System.currentTimeMillis();
        if (invincible && now > invincibleUntil) invincible = false;
        if (doubleScore && now > doubleScoreUntil) doubleScore = false;
    }
    public boolean isInvincible() { return invincible; }
    public boolean hasDoubleScore() { return doubleScore; }

    public boolean onHit() {
        // false = die
        // true = keepp go on ( revive success)
        return this.onHit(this);
    }

    public void resetStates() {
        invincible = false; doubleScore = false;
        invincibleUntil = 0; doubleScoreUntil = 0;
        hasRevive = false;
    }

    // ====== GameObject ======
    @Override public void update(GamePanel gp) { /*  jump/gravity */ }
    @Override public void render(Graphics g) {
    
        tryLoadSprite();
        if (sprite != null) {
            g.drawImage(sprite, (int)x, (int)y, (int)w, (int)h, null);
        } else {
            g.setColor(isInvincible() ? Color.CYAN : new Color(255, 200, 80));
            g.fillRect((int)x, (int)y, (int)w, (int)h);
        }
    }

    // ====== Skill defaults ======
    @Override public boolean canBypassObstacle(int currentScore) { return false; }//use skill from skill interface
    @Override public boolean onHit(Player p) { return false; }
    @Override public double baseScoreMultiplier() { return 1.0; }
}

//change skill

class DoctorAn extends Player {
    
    public DoctorAn() {
        name = "Doctor An";
        this.hasRevive = true;
    }
    
    @Override
    public boolean onHit(Player p) {
        if (hasRevive) {
            hasRevive = false;
            addInvincible(1500);
            return true; 
        }
        return false;
    }
}

class Chishiya extends Player {
    
    public Chishiya() {
        name = "Chishiya";
    }
    
    @Override
    public boolean canBypassObstacle(int currentScore) {
        return currentScore >= 0 && currentScore <= 50;
    }
}

class Usagi extends Player {
    
    public Usagi() {
        name = "Usagi";
    }
    
    @Override
    public double baseScoreMultiplier() { return 1.5; }
}
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.*;
import java.awt.event.*;

public class GamePanel extends JPanel {
    // Constant
    public static final int W = 960, H = 540, GROUND_Y = 420;//Screen and Ground

    //Object use for loop
    private javax.swing.Timer timer; //
    private final List<GameObject> objects = new ArrayList<>();
    private final List<GameObject> toAdd = new ArrayList<>();
    private final List<GameObject> toRemove = new ArrayList<>();
    
    //components
    private final Player player;
    private final ScoreManager score = new ScoreManager();
    private final BackgroundManager bg = new BackgroundManager();
    private SpawnManager spawner;
    
    public boolean isGameOver() { return gameOver; }
    
    
    //status
    private boolean running = false;
    private boolean gameOver = false;
    private boolean reachedEnd = false; //finish score?

    // speed run increase by map
    private double worldSpeed = 4.0;

    public GamePanel(Player player) {
        setFocusable(true);
        setBackground(Color.BLACK);
        this.player = player;
        player.setPosition(150, GROUND_Y - player.h);

        // Ground first
        objects.add(new Platform(0, GROUND_Y, W * 2, 24, false));

        setupKeyBindings();
    }

    public void startGame() {
        if (running) return;
        running = true;

        // call SpawnManager
        spawner = new SpawnManager(this);
        new Thread(spawner, "SpawnManager").start();

        // 60 FPS
        timer = new javax.swing.Timer(1000 / 60, e -> gameTick());
        timer.start();
    }

    private void gameTick() {
        if (!running) return;

        // update buff 
        player.tickBuffs();

        // Chanhe map
        bg.update(score.getScore());

        // increase speend map by map
        worldSpeed = 4.0 + (score.getScore() / 200.0);

        // update obj
        for (GameObject o : objects) {
            o.update(this);
            if (!(o instanceof Player)) {
                o.x -= worldSpeed; // Player run
            }
            // delete obj out screen
            if (o.x + o.w < -200) {
                toRemove.add(o);
            }
        }

        // Player with Ground
        boolean onGround = false;
        for (GameObject o : objects) {
            if (o instanceof Platform) {
                if (Collision.rectRect(player.getBoundsAfterY(), o.getBounds())) {
                    onGround = true;
                    player.landOn(((Platform) o).y - player.h);
                }
            }
        }
        if (!onGround) player.applyGravity();//in air
        
        if (player.y > H) {
            boolean revived = player.onHit(); // true = survive (revive success)
            if (revived) {// 
                player.setPosition(150, GROUND_Y - player.h);
                player.vy = 0;
            } else {
                gameOver = true;
                running = false;
                timer.stop();
            }
        }

        // coin/gold/item
        for (GameObject o : objects) {
            if (o == player) continue;
            if (Collision.rectRect(player.getBounds(), o.getBounds())) {
                if (o instanceof Collectible) {//get coins delete coins
                    ((Collectible) o).onCollect(this, player, score);
                    toRemove.add(o);
                } else if (o instanceof Obstacle) {
                    // if have skill invincible can go free
                    if (player.isInvincible() || player.canBypassObstacle(score.getScore())) {
                        toRemove.add(o);
                    } else {
                        // get hit -> 
                        if (!player.onHit()) {//die
                            gameOver = true;
                            running = false;
                            timer.stop();
                        } else {
                            // revive
                            toRemove.add(o);
                        }
                    }
                }
            }
        }

        // score =  500 End Game
        if (score.getScore() >= 500 && !reachedEnd) {
            reachedEnd = true;
            running = false;
            timer.stop();
        }

        // apply add/remove
        if (!toRemove.isEmpty()) {
            objects.removeAll(toRemove);
            toRemove.clear();
        }
        if (!toAdd.isEmpty()) {
            objects.addAll(toAdd);
            toAdd.clear();
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // draw background by map
        bg.render(g, getWidth(), getHeight());

        // draw object
        for (GameObject o : objects) {
            o.render(g);
        }
        player.render(g); // ให้อยู่บนสุด

        // UI
        g.setColor(Color.WHITE);
        g.setFont(g.getFont().deriveFont(Font.BOLD, 18f));
        g.drawString("Score: " + score.getScore(), 20, 30);
        g.drawString("Stage: " + bg.getStageName(), 20, 55);
        if (player.isInvincible()) g.drawString("INVINCIBLE", 20, 80);
        if (score.isDoubleScore()) g.drawString("SCORE x2", 20, 105);

        if (gameOver) {
            drawCenterText(g, "GAME OVER (Press R to Restart)", 36);
        } else if (reachedEnd) {
            drawCenterText(g, "CONGRATS! YOU REACHED 500 (Press R to Restart)", 30);
        }
    }

    private void drawCenterText(Graphics g, String text, int size) {
        Font f = g.getFont().deriveFont(Font.BOLD, size);
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(text)) / 2;
        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g.setColor(Color.BLACK);
        g.fillRect(0, y - fm.getAscent() - 10, getWidth(), fm.getHeight() + 20);
        g.setColor(Color.YELLOW);
        g.drawString(text, x, y);
    }

    private void setupKeyBindings() {
        // Jump: SPACE / W / UP
        addAction("jump", KeyStroke.getKeyStroke("SPACE"), () -> player.jump());
        addAction("jumpW", KeyStroke.getKeyStroke("W"), () -> player.jump());
        addAction("jumpUp", KeyStroke.getKeyStroke("UP"), () -> player.jump());

        // Crouch: S / DOWN (press = crouch, release = stand)
        addAction("crouchOn", KeyStroke.getKeyStroke("pressed S"), () -> player.setCrouch(true));
        addAction("crouchOff", KeyStroke.getKeyStroke("released S"), () -> player.setCrouch(false));
        addAction("crouchOn2", KeyStroke.getKeyStroke("pressed DOWN"), () -> player.setCrouch(true));
        addAction("crouchOff2", KeyStroke.getKeyStroke("released DOWN"), () -> player.setCrouch(false));

        // Restart
        addAction("restart", KeyStroke.getKeyStroke("R"), () -> {
            if (gameOver || reachedEnd) {
                restart();
            }
        });
    }

    private void addAction(String name, KeyStroke key, Runnable r) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(key, name);
        getActionMap().put(name, new AbstractAction() {
            public void actionPerformed(ActionEvent e) { r.run(); }
        });
    }

    private void restart() {
        objects.clear();
        toAdd.clear();
        toRemove.clear();
        score.reset();
        bg.reset();
        player.resetStates();
        player.setPosition(150, GROUND_Y - player.h);
        objects.add(new Platform(0, GROUND_Y, W * 2, 24, false));
        gameOver = false;
        reachedEnd = false;
        running = true;
        timer.start();
    }

    // ===== helper สำหรับสแปวน/เพิ่มวัตถุจาก Thread อื่น =====
    public void addObject(GameObject o) { toAdd.add(o); }

    // ===== Getter/setter =====
    public Player getPlayer() { return player; }
    public ScoreManager getScore() { return score; }
    public BackgroundManager getBg() { return bg; }
    public double getWorldSpeed() { return worldSpeed; }
}
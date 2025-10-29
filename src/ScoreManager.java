import java.util.Timer;
import java.util.TimerTask;

public class ScoreManager {
    private int score = 0;
    private boolean doubleScore = false;

    public void add(int base, Player p) {
        double m = (doubleScore ? 2.0 : 1.0) * p.baseScoreMultiplier();
        score += Math.round(base * m);
    }

    public int getScore() { return score; }
    public void reset() { score = 0; doubleScore = false; }

    public boolean isDoubleScore() { return doubleScore; }
    public void setDoubleScore(boolean v) { doubleScore = v; }

    // ปิด x2 อัตโนมัติหลัง ms (ใช้ java.util.Timer ง่ายๆ)
    public void scheduleDoubleScoreOff(long ms) {
        Timer t = new Timer();
        t.schedule(new TimerTask(){
            @Override public void run() { doubleScore = false; }
        }, ms);
    }
}

package backend.entities;

import backend.managers.AssetLoader;
import backend.utils.GameConstants;
import java.awt.*;
import java.util.Random;

public class BossEnemy extends FlyingQuestion {

    public int maxHp;
    public int currentHp;
    public String name;
    public boolean isMiniBoss;
    public int difficulty;

    // Animation States
    private enum State { IDLE, ATTACKING, HURT }
    private State currentState = State.IDLE;
    private int stateTimer = 0;
    private int animTick = 0;
    private final int TICKS_PER_FRAME = 20;

    // Visuals
    public int width;
    public int height;
    private float floatTimer = 0;
    private Random rng = new Random();

    // Logic Vars
    public int currentPhase = 0;
    private int lastPhase = 0;
    public boolean isDying = false;
    public float deathTimer = 1.5f;
    public boolean isEntering = true;
    public float entranceTimer = 3.0f;
    public float maxEntranceTime = 3.0f;
    public float phaseFlashTimer = 0;
    private double anchorX, anchorY;

    public BossEnemy(int difficulty, int screenWidth, boolean isMiniBoss) {
        super("BOSS", 0, difficulty, null);
        this.difficulty = difficulty;
        this.isMiniBoss = isMiniBoss;

        if (isMiniBoss) {
            this.name = "MIDTERMS EXAM";
            this.maxHp = 30;
            this.width = 150;
            this.height = 150;
            this.anchorX = screenWidth - 250;
            this.anchorY = 150;
        } else {
            this.name = "FINAL EXAM";
            this.maxHp = 100 * difficulty;
            this.width = 300;
            this.height = 400;
            this.anchorX = screenWidth - 400;
            this.anchorY = 60;
        }

        // Start off-screen
        this.x = screenWidth + 300;
        this.y = anchorY;
        this.currentHp = maxHp;
    }

    public void update(double deltaTime) {
        if (isDying) {
            deathTimer -= deltaTime;
            return;
        }
        // Entrance Logic
        if (isEntering) {
            entranceTimer -= deltaTime;
            double progress = 1.0 - (entranceTimer / maxEntranceTime);
            double ease = 1 - Math.pow(1 - progress, 3);
            double startX = GameConstants.SCREEN_WIDTH + 300;
            this.x = startX + (anchorX - startX) * ease;
            if (entranceTimer <= 0) isEntering = false;
            return;
        }

        if (phaseFlashTimer > 0) phaseFlashTimer -= deltaTime * 2.0;
        updatePhaseState();

        // Animation Timers
        animTick++;
        if (stateTimer > 0) {
            stateTimer--;
            if (stateTimer <= 0) currentState = State.IDLE;
        }

        // Float Physics
        floatTimer += deltaTime * 2.5f;
        applyVisualEffects();
    }

    public void triggerAttack() {
        if (!isMiniBoss) {
            currentState = State.ATTACKING;
            stateTimer = 45;
        }
    }

    private void updatePhaseState() {
        float hpPercent = (float) currentHp / maxHp;
        int newPhase = 0;
        if (isMiniBoss) newPhase = (hpPercent <= 0.50) ? 1 : 0;
        else {
            if (hpPercent <= 0.33) newPhase = 2;
            else if (hpPercent <= 0.66) newPhase = 1;
            else newPhase = 0;
        }
        if (newPhase != lastPhase) {
            lastPhase = newPhase;
            currentPhase = newPhase;
            this.phaseFlashTimer = 1.0f;
        }
    }

    private void applyVisualEffects() {
        double drawX = anchorX;
        double drawY = anchorY;
        drawY += Math.sin(floatTimer) * 5.0; // Float

        if (currentPhase == 2 && !isMiniBoss) {
            drawX += rng.nextInt(8) - 4; // Rage Shake
            drawY += rng.nextInt(8) - 4;
        }
        if (phaseFlashTimer > 0) {
            drawX += rng.nextInt(20) - 10; // Hurt Shake
            drawY += rng.nextInt(20) - 10;
        }
        this.x = drawX;
        this.y = drawY;
    }

    public boolean takeDamage(int damage) {
        if (isDying || isEntering) return false;
        this.currentHp -= damage;
        this.anchorX += isMiniBoss ? 15 : 5;

        if (!isMiniBoss) {
            currentState = State.HURT;
            stateTimer = 30;
        }
        if (this.currentHp <= 0) {
            this.currentHp = 0;
            isDying = true;
        }
        return true;
    }

    public void drawBoss(Graphics g) {
        if (isDying) {
            Graphics2D g2d = (Graphics2D) g;
            java.awt.geom.AffineTransform old = g2d.getTransform();
            g2d.translate(x + width/2, y + height/2);
            g2d.rotate(Math.toRadians(360 * (1.5 - deathTimer)));
            g2d.scale(deathTimer/1.5, deathTimer/1.5);
            g2d.setColor(Color.DARK_GRAY);
            g2d.fillRect(-width/2, -height/2, width, height);
            g2d.setTransform(old);
            return;
        }

        Image imgToDraw = null;

        if (isMiniBoss) {
            // Use AssetLoader for MiniBoss
            imgToDraw = AssetLoader.bossMini;
        } else {
            // Use AssetLoader for FinalBoss Animation
            if (currentState == State.HURT) imgToDraw = AssetLoader.bossHurt;
            else if (currentState == State.ATTACKING) imgToDraw = AssetLoader.bossAttack;
            else {
                if (AssetLoader.bossIdle != null && AssetLoader.bossIdle.length > 0) {
                    int idx = (animTick / TICKS_PER_FRAME) % AssetLoader.bossIdle.length;
                    imgToDraw = AssetLoader.bossIdle[idx];
                }
            }
        }

        if (imgToDraw != null) {
            g.drawImage(imgToDraw, (int)x, (int)y, width, height, null);
        } else {
            // Fallback if image is null
            g.setColor(Color.RED);
            g.fillRect((int)x, (int)y, width, height);
        }

        drawPhaseOverlays(g);
        if (!isEntering) drawHealthBar(g);
    }

    private void drawPhaseOverlays(Graphics g) {
        if (!isMiniBoss && currentPhase == 2) {
            g.setColor(new Color(255, 0, 0, 100));
            g.fillRect((int)x, (int)y, width, height);
        }
        if (isMiniBoss && currentPhase == 1) {
            g.setColor(new Color(255, 255, 0, 50));
            g.fillRect((int)x, (int)y, width, height);
        }
    }

    private void drawHealthBar(Graphics g) {
        int barWidth = width;
        int barHeight = 10;
        int barX = (int)x;
        int barY = (int)y - 20;
        g.setColor(Color.BLACK); g.fillRect(barX - 2, barY - 2, barWidth + 4, barHeight + 4);
        g.setColor(Color.GRAY); g.fillRect(barX, barY, barWidth, barHeight);
        float hpPercent = (float) currentHp / maxHp;
        if (hpPercent > 0.5) g.setColor(Color.GREEN);
        else if (hpPercent > 0.2) g.setColor(Color.ORANGE);
        else g.setColor(Color.RED);
        g.fillRect(barX, barY, (int)(barWidth * hpPercent), barHeight);
    }

    public void setQuestion(FlyingQuestion q) { this.text = q.text; this.answer = q.answer; }
}
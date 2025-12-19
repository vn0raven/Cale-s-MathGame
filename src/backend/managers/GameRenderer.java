package backend.managers;

import backend.entities.PlayerCharacter;
import backend.entities.BossEnemy;
import java.awt.*;

public class GameRenderer {

    // --- VISUAL STATE ---
    private float shakeTimer = 0;
    private float shakeIntensity = 8.0f;

    // --- FLASH / TRANSITION STATE ---
    private float flashTimer = 0;
    private float flashDuration = 0;
    private String flashText = "";
    private Color flashColor = Color.WHITE;
    private boolean isBossClear = false;

    // --- PARTICLE SYSTEM ---
    private ParticleManager particleManager = new ParticleManager();

    public void update(double deltaTime) {
        if (shakeTimer > 0) {
            shakeTimer -= deltaTime;
            if (shakeTimer < 0) shakeTimer = 0;
        }

        if (flashTimer > 0) {
            flashTimer -= deltaTime;
            if (flashTimer < 0) flashTimer = 0;

            if (isBossClear && flashTimer > 0.5f && Math.random() < 0.3) {
                int rx = (int)(Math.random() * 800);
                int ry = (int)(Math.random() * 600);
                spawnParticles(rx, ry, 3);
            }
        }

        particleManager.update();
    }

    public void spawnParticles(int x, int y, int type) {
        if (type == 1) particleManager.spawnExplosion(x, y, Color.WHITE, 10, 5.0f);
        else if (type == 2) particleManager.spawnExplosion(x, y, Color.ORANGE, 30, 8.0f);
        else if (type == 3) particleManager.spawnExplosion(x, y, new Color(255, 215, 0), 50, 10.0f);
        else if (type == 4) particleManager.spawnExplosion(x, y, Color.CYAN, 100, 15.0f);
    }

    public void triggerShake(float duration) { this.shakeTimer = duration; }

    public void triggerRecessUI(float duration) {
        this.flashDuration = duration; this.flashTimer = duration;
        this.flashText = "RECESS TIME !"; this.flashColor = new Color(100, 200, 255);
        this.isBossClear = false;
    }

    public void triggerBossClear(float duration) {
        this.flashDuration = duration; this.flashTimer = duration;
        this.flashText = "EXAM PASSED !"; this.flashColor = new Color(50, 205, 50);
        this.isBossClear = true;
    }

    public void triggerFlash(float duration) {
        this.flashDuration = duration; this.flashTimer = duration;
        this.flashText = ""; this.flashColor = Color.WHITE;
        this.isBossClear = false;
    }

    public void draw(Graphics g, PlayerCharacter student, QuestionManager qm, WaveManager wm, boolean isBossActive, boolean cheatInfiniteBoss, int screenWidth, int screenHeight) {
        Graphics2D g2d = (Graphics2D) g.create();

        // 1. SHAKE
        if (shakeTimer > 0) {
            int offsetX = (int) ((Math.random() * shakeIntensity * 2) - shakeIntensity);
            int offsetY = (int) ((Math.random() * shakeIntensity * 2) - shakeIntensity);
            g2d.translate(offsetX, offsetY);
        }

        // 2. ENTITIES
        if (student != null) student.draw(g2d);
        if (qm != null) qm.draw(g2d);

        // 3. PARTICLES
        particleManager.draw(g2d);

        // 4. BOSS EFFECTS
        if (qm != null && qm.activeBoss != null) {
            BossEnemy boss = qm.activeBoss;
            if (boss.phaseFlashTimer > 0) {
                float alpha = boss.phaseFlashTimer;
                if(alpha > 0.8f) alpha = 0.8f;
                g2d.setColor(new Color(1.0f, 1.0f, 1.0f, alpha));
                g2d.fillRect(0, 0, screenWidth, screenHeight);
            }
            if (boss.isEntering) {
                drawEntranceWarning(g2d, boss, screenWidth, screenHeight);
            }
        }

        // 5. OVERLAYS
        if (flashTimer > 0) {
            drawFlashOverlay(g2d, screenWidth, screenHeight);
        }

        g2d.dispose();
    }

    // --- HELPER: PERFECT CENTER UI DRAWING ---
    private void drawFlashOverlay(Graphics2D g2d, int w, int h) {
        float alpha = flashTimer / flashDuration;
        if (alpha > 1.0f) alpha = 1.0f;

        int alphaInt = (int)(150 * alpha);
        if(isBossClear) alphaInt = (int)(200 * alpha);

        g2d.setColor(new Color(flashColor.getRed(), flashColor.getGreen(), flashColor.getBlue(), alphaInt));
        g2d.fillRect(0, 0, w, h);

        if (!flashText.isEmpty() && alpha > 0.2f) {
            g2d.setColor(Color.WHITE);

            // Pulse Animation
            float scale = 1.0f + (float)Math.sin(System.currentTimeMillis() * 0.005) * 0.1f;
            Font font = new Font("Impact", Font.BOLD, (int)(60 * scale));
            g2d.setFont(font);

            FontMetrics fm = g2d.getFontMetrics();
            int textW = fm.stringWidth(flashText);

            // Vertical Centering
            int textY = (h / 2) + ((fm.getAscent() - fm.getDescent()) / 2);
            int cx = w / 2;

            // Shadow
            g2d.setColor(Color.BLACK);
            g2d.drawString(flashText, cx - textW/2 + 4, textY + 4);

            // Main Text
            g2d.setColor(Color.YELLOW);
            g2d.drawString(flashText, cx - textW/2, textY);

            // Subtext
            g2d.setFont(new Font("Arial", Font.BOLD, 20));
            FontMetrics subFm = g2d.getFontMetrics();
            String sub = isBossClear ? "Get ready for the next term!" : "Bonus points active!";
            int subW = subFm.stringWidth(sub);

            g2d.setColor(Color.WHITE);
            g2d.drawString(sub, cx - subW/2, textY + 50);
        }
    }

    private void drawEntranceWarning(Graphics2D g2d, BossEnemy boss, int screenW, int screenH) {
        float t = boss.entranceTimer;
        boolean showFlash = (t > 2.0 && t < 2.3) || (t > 1.4 && t < 1.7) || (t > 0.8 && t < 1.1);

        if (showFlash) {
            g2d.setColor(new Color(0, 0, 0, 150));
            g2d.fillRect(0, 0, screenW, screenH);

            Color warningColor = boss.isMiniBoss ? Color.YELLOW : Color.RED;
            String msg = boss.isMiniBoss ? "WARNING: MIDTERMS !" : "WARNING: FINALS !";

            int stripHeight = 120;
            int stripY = (screenH / 2) - (stripHeight / 2);

            g2d.setColor(warningColor);
            g2d.fillRect(0, stripY, screenW, stripHeight);

            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(5));
            g2d.drawLine(0, stripY, screenW, stripY);
            g2d.drawLine(0, stripY + stripHeight, screenW, stripY + stripHeight);

            g2d.setFont(new Font("Impact", Font.BOLD, 60));
            FontMetrics fm = g2d.getFontMetrics();
            int tx = (screenW - fm.stringWidth(msg)) / 2;

            int ty = (screenH / 2) + ((fm.getAscent() - fm.getDescent()) / 2);

            g2d.drawString(msg, tx, ty);
        }
    }
}
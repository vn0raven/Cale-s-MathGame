package backend.entities;

import backend.core.GameController;
import backend.managers.AssetLoader; // [IMPORT] Centralized Assets
import java.awt.*;

public class PlayerCharacter {

    // --- POSITION & SIZE ---
    public int x, y;
    public int width = 250;
    public int height = 380;

    // --- ANIMATION STATES ---
    private enum State { IDLE, ATTACKING, HURT }
    private State currentState = State.IDLE;

    // --- TIMING ---
    private int stateTimer = 0;
    private int animTick = 0;
    private final int TICKS_PER_FRAME = 17;

    public PlayerCharacter(int screenHeight) {
        this.x = -5;
        this.y = 30;

        }

    // --- UPDATE LOOP ---
    public void update() {
        animTick++;

        if (stateTimer > 0) {
            stateTimer--;
            if (stateTimer <= 0) {
                currentState = State.IDLE;
                animTick = 0;
            }
        }
    }

    // --- ACTIONS ---
    public void attack() {
        currentState = State.ATTACKING;
        stateTimer = 75;
    }

    public void takeDamage() {
        currentState = State.HURT;
        stateTimer = 75;
    }

    // --- DRAWING ---
    public void draw(Graphics g) {
        // 1. COMBO GLOW EFFECT
        if (GameController.isComboActive) {
            Graphics2D g2d = (Graphics2D) g;
            g2d.setColor(new Color(255, 215, 0, 80));
            g2d.fillOval(x + 20, y + 20, width - 40, height - 20);

            g2d.setColor(Color.YELLOW);
            if (Math.random() > 0.7) {
                int px = x + (int)(Math.random() * width);
                int py = y + (int)(Math.random() * height);
                g2d.fillRect(px, py, 4, 4);
            }
        }

        // 2. DETERMINE IMAGE (Using AssetLoader)
        Image imgToDraw = null;

        if (currentState == State.HURT) {
            imgToDraw = AssetLoader.playerSad;
        }
        else if (currentState == State.ATTACKING) {
            imgToDraw = AssetLoader.playerHappy;
        }
        else {
            // Idle Animation Loop
            if (AssetLoader.playerIdle != null && AssetLoader.playerIdle.length > 0) {
                int frameIndex = (animTick / TICKS_PER_FRAME) % AssetLoader.playerIdle.length;
                imgToDraw = AssetLoader.playerIdle[frameIndex];
            }
        }

        // 3. DRAW
        if (imgToDraw != null) {
            g.drawImage(imgToDraw, x, y, width, height, null);
        } else {
            // Fallback (Magenta Box) if assets failed to load
            g.setColor(Color.MAGENTA);
            g.fillRect(x, y, width, height);
        }
    }
}
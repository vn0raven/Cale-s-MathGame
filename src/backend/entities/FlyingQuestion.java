package backend.entities;

import backend.utils.GameConstants;
import backend.managers.QuestionImages; // [FIX] Import to get the image loader
import java.awt.Image; // [FIX] Import for the Image object

public class FlyingQuestion {
    public String text;
    public int answer;
    public double x, y;
    public double speed;
    public boolean isActive = true;

    // Logic Flags
    public boolean isHealer = false;
    public boolean isBoss = false; // Logic for Boss Fights
    public boolean isReturning = false; // Logic for Boss returning projectiles

    public Image sprite;

    public FlyingQuestion(String text, int answer, int difficulty, Image sprite) {
        this.text = text;
        this.answer = answer;
        this.speed = 50 + (difficulty * 20);

        // Force X to start at the right edge immediately.
        this.x = GameConstants.SCREEN_WIDTH;
        this.sprite = sprite;

    }

    public void move(double deltaTime) {
        if (!isReturning) {
            // Normal: Move Left (towards player)
            this.x -= speed * deltaTime;
        } else {
            // Returning: Move Right (towards boss)
            this.x += (speed * 3) * deltaTime;
        }
    }
}
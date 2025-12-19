package backend.entities;

import java.awt.*;

public class FloatingText {
    public double x, y;
    public String text;
    public Color color;
    public boolean isActive = true;

    private float lifeTime = 1.0f; // Exists for 1 second
    private float floatSpeed = 30.0f; // Pixels per second up

    public FloatingText(double x, double y, String text, Color color) {
        this.x = x;
        this.y = y;
        this.text = text;
        this.color = color;
    }

    public void update(double deltaTime) {
        // Float Up
        y -= floatSpeed * deltaTime;

        // Count down life
        lifeTime -= deltaTime;
        if (lifeTime <= 0) {
            isActive = false;
        }
    }

    public void draw(Graphics g) {
        if (!isActive) return;

        // Fade out effect (Alpha)
        int alpha = (int)(255 * lifeTime);
        if (alpha > 255) alpha = 255;
        if (alpha < 0) alpha = 0;

        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
        g.setFont(new Font("Arial", Font.BOLD, 24));
        g.drawString(text, (int)x, (int)y);
    }
}
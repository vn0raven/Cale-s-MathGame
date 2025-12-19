package backend.entities;

import java.awt.*;

public class Particle {
    private float x, y;
    private float dx, dy; // Velocity
    private float size;
    private Color color;
    private float life = 1.0f; // 1.0 = Full life, 0.0 = Dead
    private float decay;       // How fast it dies

    public Particle(float x, float y, Color c, float speed, float size) {
        this.x = x;
        this.y = y;
        this.color = c;
        this.size = size;

        // Random Direction
        double angle = Math.random() * Math.PI * 2;
        this.dx = (float) Math.cos(angle) * speed;
        this.dy = (float) Math.sin(angle) * speed;

        // Random decay speed (some last longer than others)
        this.decay = 0.02f + (float)(Math.random() * 0.03f);
    }

    public boolean update() {
        x += dx;
        y += dy;

        dy += 0.2f;

        dx *= 0.95f;

        life -= decay;
        return life > 0; // Return false if dead
    }

    public void draw(Graphics2D g2d) {
        int alpha = (int)(255 * life);
        if (alpha < 0) alpha = 0;
        if (alpha > 255) alpha = 255;

        g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
        g2d.fillRect((int)x, (int)y, (int)size, (int)size);
    }
}
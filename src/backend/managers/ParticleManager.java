package backend.managers;

import backend.entities.Particle;
import java.awt.*;

public class ParticleManager {

    private static final int MAX_PARTICLES = 2000;
    private Particle[] particles = new Particle[MAX_PARTICLES];
    private int particleCount = 0;

    public void spawnExplosion(int x, int y, Color color, int count, float speed) {
        for (int i = 0; i < count; i++) {
            // Safety check: Don't spawn if array is full
            if (particleCount >= MAX_PARTICLES) return;

            float size = 4 + (float)(Math.random() * 4); // Random size 4-8px

            // Add to the end of the active list
            particles[particleCount] = new Particle(x, y, color, speed, size);
            particleCount++;
        }
    }

    public void update() {
        for (int i = 0; i < particleCount; i++) {
            boolean alive = particles[i].update();

            if (!alive) {
                // --- FAST REMOVE (Swap-and-Pop) ---
                // 1. Overwrite the dead particle with the LAST active particle
                particles[i] = particles[particleCount - 1];

                // 2. Null out the old last spot (helps GC)
                particles[particleCount - 1] = null;

                // 3. Shrink the count
                particleCount--;

                // 4. Decrement i so we check the particle we just swapped in next frame
                i--;
            }
        }
    }

    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        // Only loop through active particles
        for (int i = 0; i < particleCount; i++) {
            particles[i].draw(g2d);
        }
    }
}
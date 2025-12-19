package backend.managers;

import backend.utils.MathEngine;
import backend.utils.SpawnUtils;
import backend.entities.FlyingQuestion;
import backend.entities.BossEnemy;
import backend.entities.FloatingText;
import backend.utils.GameConstants;

import java.awt.*;

public class QuestionManager {

    private MathEngine engine = new MathEngine();
    private FlyingQuestion[] questions = new FlyingQuestion[10];
    private FloatingText[] effects = new FloatingText[50];
    // --- RECESS STATE ---
    private boolean isRecessActive = false;
    public void setRecessActive(boolean active) {
        this.isRecessActive = active;
    }
    private Image getQuestionSprite() {
        if (isRecessActive) {
            return QuestionImages.getRandomFood();
        }
        return QuestionImages.getRandomNormal();
    }

    public BossEnemy activeBoss = null;

    // --- SPAWNING ---
    public void spawn(int difficulty, float speedMultiplier) {

        // 1. BOSS LOGIC
        if (activeBoss != null) {

            // If boss is entering, wait.
            if (activeBoss.isEntering) {
                return;
            }

            int slot = SpawnUtils.findEmptySlot(questions);
            if (slot != -1) {
                FlyingQuestion projectile = engine.generate(difficulty);

                // Assign sprite
                projectile.sprite = getQuestionSprite();

                // Position: Center-Left of the Boss
                projectile.x = activeBoss.x - 50;
                projectile.y = activeBoss.y + (activeBoss.height / 2) - 25;

                projectile.speed *= speedMultiplier;

                questions[slot] = projectile;

                // Trigger Boss Animation
                activeBoss.triggerAttack();
            }
            return;
        }

        // 2. NORMAL LOGIC
        int slot = SpawnUtils.findEmptySlot(questions);
        if (slot != -1) {
            FlyingQuestion newQ = engine.generate(difficulty);

            newQ.speed *= speedMultiplier;

            newQ.sprite = getQuestionSprite();
            newQ.y = SpawnUtils.getSafeY(questions);
            questions[slot] = newQ;
        }
    }

    public void spawnBoss(boolean isMiniBoss, int screenWidth, int difficulty) {
        clearAll();
        activeBoss = new BossEnemy(difficulty, screenWidth, isMiniBoss);

        // Bosses usually have their own logic, but we generate one starter question
        FlyingQuestion smartQ = engine.generate(difficulty);
        smartQ.sprite = getQuestionSprite();
        activeBoss.setQuestion(smartQ);

        System.out.println(" [SYSTEM] BOSS SPAWNED: " + activeBoss.name);
    }

    public void spawnBonusQuestion(int difficulty) {
        int slot = SpawnUtils.findEmptySlot(questions);
        if (slot != -1) {
            FlyingQuestion bonusQ = engine.generate(difficulty);
            bonusQ.sprite = QuestionImages.getRandomFood();
            bonusQ.isHealer = true;
            bonusQ.isBoss = false;
            bonusQ.x = GameConstants.SCREEN_WIDTH;
            bonusQ.y = SpawnUtils.getSafeY(questions);

            // Bonus questions are naturally fast, but we can scale them slightly too if desired
            bonusQ.speed += 20;

            questions[slot] = bonusQ;
        }
    }

    // --- UPDATE LOOP ---

    public boolean update(double deltaTime) {
        if (activeBoss != null) {
            activeBoss.update(deltaTime);
        }

        boolean damageTaken = false;

        // 1. Update Questions
        for (FlyingQuestion q : questions) {
            if (q != null && q.isActive) {
                q.move(deltaTime);

                // Boss Boomerang Logic (Player deflected it back)
                if (q.isReturning && activeBoss != null) {
                    if (q.x >= activeBoss.x) {
                        boolean hitRegistered = activeBoss.takeDamage(10);
                        if (hitRegistered) {
                            addEffect(activeBoss.x + 50, activeBoss.y + 20, "-10", Color.WHITE);
                            q.isActive = false;
                        }
                    }
                }
                // Normal Hit Logic (Question hits Player on Left)
                else if (q.x < 0) {
                    q.isActive = false;
                    damageTaken = true;
                }
            }
        }

        // 2. Update Effects
        for (int i = 0; i < effects.length; i++) {
            if (effects[i] != null) {
                effects[i].update(deltaTime);
                if (!effects[i].isActive) {
                    effects[i] = null;
                }
            }
        }

        if (activeBoss != null && activeBoss.isDying && activeBoss.deathTimer <= 0) {
            activeBoss = null;
        }

        return damageTaken;
    }

    // --- DRAWING ---

    public void draw(Graphics g) {
        if (activeBoss != null) activeBoss.drawBoss(g);

        for (FlyingQuestion q : questions) {
            if (q != null && q.isActive) {
                // Draw Sprite or Fallback Box
                if (q.sprite != null) {
                    g.drawImage(q.sprite, (int)q.x, (int)q.y, 160, 50, null);
                } else {
                    if (q.isHealer) g.setColor(new Color(255, 215, 0));
                    else if (q.isReturning) g.setColor(Color.ORANGE);
                    else g.setColor(Color.RED);
                    g.fillRect((int)q.x, (int)q.y, 160, 50);
                }

                // Draw Text
                g.setColor(Color.BLACK);
                g.setFont(new Font("Arial", Font.BOLD, 18));
                FontMetrics fm = g.getFontMetrics();
                int textWidth = fm.stringWidth(q.text);
                int textHeight = fm.getAscent();
                int x = (int) q.x + (160 - textWidth) / 2;
                int y = (int) q.y + (50 - fm.getHeight()) / 2 + textHeight;
                g.drawString(q.text, x, y);
            }
        }

        for (int i = 0; i < effects.length; i++) {
            if (effects[i] != null) {
                effects[i].draw(g);
            }
        }
    }

    private void addEffect(double x, double y, String text, Color color) {
        for (int i = 0; i < effects.length; i++) {
            if (effects[i] == null) {
                effects[i] = new FloatingText(x, y, text, color);
                return;
            }
        }
    }

    public FlyingQuestion checkAnswer(int input) {
        for (FlyingQuestion q : questions) {
            if (q != null && q.isActive && q.answer == input) {
                if (activeBoss != null) {
                    // Deflect back to boss
                    q.isReturning = true;
                    q.answer = -9999; // Impossible to answer again
                    return q;
                } else {
                    // Destroy question
                    q.isActive = false;
                    return q;
                }
            }
        }
        return null;
    }

    public void clearAll() {
        for(int i=0; i<questions.length; i++) questions[i] = null;
        for(int i=0; i<effects.length; i++) effects[i] = null;
    }

    public void triggerRecessExplosion(GameRenderer renderer) {
        for (int i = 0; i < questions.length; i++) {
            if (questions[i] != null && questions[i].isActive) {
                if (renderer != null) {
                    renderer.spawnParticles((int)questions[i].x, (int)questions[i].y, 2);
                }
                questions[i] = null;
            }
        }
    }
}
package backend.core;

import backend.entities.PlayerCharacter;
import backend.managers.WaveManager;
import backend.managers.*;
import backend.utils.GameConstants;
import ui.components.GameHUD;

import javax.swing.*;
import java.util.Random;

public class LevelController {

    // --- MANAGERS & MODELS ---
    public QuestionManager questionManager;
    public WaveManager waveManager;
    public GameRenderer renderer;
    public PlayerCharacter student;
    public SoundManager sound;

    // --- GAME STATE ---
    private int difficulty;
    private boolean isPaused = false;
    private boolean isBossActive = false;
    private boolean cheatInfiniteBoss = false;
    private boolean loseSoundPlayed = false;

    // --- TIMERS ---
    private Timer gameTimer;
    private Timer spawnTimer;
    private long lastTime;
    private Random rng = new Random();

    // --- VIEW CALLBACKS ---
    private Runnable onRepaint;
    private Runnable onLevelAdvance;
    private Runnable onGameOver;

    public LevelController(int difficulty, Runnable onRepaint, Runnable onLevelAdvance, Runnable onGameOver) {
        this.difficulty = difficulty;
        this.onRepaint = onRepaint;
        this.onLevelAdvance = onLevelAdvance;
        this.onGameOver = onGameOver;

        this.questionManager = new QuestionManager();
        this.waveManager = new WaveManager();
        this.renderer = new GameRenderer();
        this.student = new PlayerCharacter(GameConstants.SCREEN_HEIGHT);

        this.waveManager.init(difficulty);
    }

    public void start() {
        int initialDelay = (int) (waveManager.getSpawnDelay() * 1000);

        spawnTimer = new Timer(initialDelay, e -> {
            if (!isPaused) {
                float speedMult = waveManager.getMoveSpeedMultiplier();
                questionManager.spawn(difficulty, speedMult);
            }
        });
        spawnTimer.start();

        lastTime = System.nanoTime();
        gameTimer = new Timer(16, e -> updateLoop());
        gameTimer.start();

        startWave();
    }

    public void stop() {
        if (gameTimer != null) gameTimer.stop();
        if (spawnTimer != null) spawnTimer.stop();
    }

    public void setPaused(boolean paused) {
        this.isPaused = paused;
        if (paused) {
            gameTimer.stop();
            spawnTimer.stop();
            if (sound != null) sound.stopMusic();
        } else {
            lastTime = System.nanoTime();
            gameTimer.start();
            spawnTimer.start();
            if (sound != null) {
                sound.buttonClick();
                sound.playMusic(0);
            }
        }
    }

    private void startWave() {
        waveManager.startWave(waveManager.getCurrentWave());
        isBossActive = false;
        cheatInfiniteBoss = false;

        if (!isBossActive) {
            int delay = (int) (waveManager.getSpawnDelay() * 1000);
            spawnTimer.setDelay(delay);
            if (!spawnTimer.isRunning()) spawnTimer.start();
        }

        if (waveManager.shouldSpawnBoss) {
            isBossActive = true;
            if (!spawnTimer.isRunning()) spawnTimer.start();
            boolean isMini = waveManager.isMiniBoss();
            if (!GameController.isStoryMode) isMini = rng.nextBoolean();
            questionManager.spawnBoss(isMini, GameConstants.SCREEN_WIDTH, this.difficulty);
        } else {
            if (!spawnTimer.isRunning()) spawnTimer.start();
        }
    }

    private void updateLoop() {
        if (isPaused) return;

        long currentTime = System.nanoTime();
        double deltaTime = (currentTime - lastTime) / 1_000_000_000.0;
        lastTime = currentTime;

        if (student != null) student.update();
        renderer.update(deltaTime);

        if (!cheatInfiniteBoss) {
            waveManager.update(deltaTime, isBossActive, questionManager, renderer);
        }

        checkWaveEvents();

        boolean damageTaken = questionManager.update(deltaTime);

        if (isBossActive && questionManager.activeBoss == null) {
            handleBossDefeat();
        }

        if (damageTaken) {
            handlePlayerDamage();
        }

        onRepaint.run();
    }

    private void checkWaveEvents() {
        if (waveManager.shouldTriggerRecess) {
            waveManager.shouldTriggerRecess = false;
            spawnTimer.stop();
            questionManager.spawnBonusQuestion(this.difficulty);
        }
        if (waveManager.shouldEndRecess) {
            waveManager.shouldEndRecess = false;
            int delay = (int) (waveManager.getSpawnDelay() * 1000);
            spawnTimer.setDelay(delay);
            spawnTimer.start();
        }
        if (waveManager.isWaveFinished) {
            if (isBossActive && questionManager.activeBoss != null) {
                questionManager.activeBoss = null;
            }
            advanceLevelLogic();
        }
    }

    private void handleBossDefeat() {
        if (cheatInfiniteBoss) cheatInfiniteBoss = false;
        renderer.triggerBossClear(2.5f);
        renderer.spawnParticles(GameConstants.SCREEN_WIDTH / 2, GameConstants.SCREEN_HEIGHT / 2, 4);
        if (sound != null) sound.playSE(6);
        advanceLevelLogic();
    }

    private void handlePlayerDamage() {
        GameController.takeDamage(10);
        if (student != null) student.takeDamage();
        renderer.triggerShake(0.5f);

        if (GameController.checkLose()) {
            stop();
            if (sound != null) sound.stopMusic();
            if (!loseSoundPlayed && sound != null) {
                sound.playSE(7);
                loseSoundPlayed = true;
            }
            onGameOver.run();
        }
    }

    private void advanceLevelLogic() {
        int next = waveManager.getCurrentWave() + 1;
        if (next <= waveManager.getMaxWaves()) {
            waveManager.startWave(next);
            startWave();
        } else {
            stop();
            onLevelAdvance.run();
        }
    }

    // --- CHEAT ACTIONS ---

    public void cheatTriggerRecess() {
        System.out.println(" [CHEAT] Forcing Recess...");

        waveManager.forceRecess();
        questionManager.triggerRecessExplosion(renderer);
        renderer.triggerRecessUI(2.0f);
        renderer.triggerShake(0.5f);

        spawnTimer.stop();
        questionManager.spawnBonusQuestion(this.difficulty);
    }

    public void cheatSkipWave() {
        if (questionManager.activeBoss != null) questionManager.activeBoss = null;
        advanceLevelLogic();
    }

    public void cheatSpawnBoss(boolean isMini) {
        this.isBossActive = true;
        this.cheatInfiniteBoss = true;
        this.waveManager.startWave(waveManager.getCurrentWave());
        this.questionManager.spawnBoss(isMini, GameConstants.SCREEN_WIDTH, this.difficulty);
    }

    public void cheatWinLevel() {
        stop();
        onLevelAdvance.run();
    }

    public void cheatLoseLevel() {
        stop();
        onGameOver.run();
    }

    // --- INPUT PROCESSING ---

    public int processInput(String rawInput, GameHUD hud, JTextField inputField) {
        if (rawInput.isEmpty()) return -1;

        boolean isCheat = CheatManager.checkCheat(rawInput, hud, inputField, this);

        if (isCheat) return 2;

        try {
            int input = Integer.parseInt(rawInput);
            var hitQ = questionManager.checkAnswer(input);

            if (hitQ != null) {
                if (student != null) student.attack();
                GameController.incrementCombo();
                if (sound != null) sound.playSE(3);
                renderer.spawnParticles((int) hitQ.x, (int) hitQ.y, 1);

                if (waveManager.isRecessActive()) {
                    GameController.heal(50);
                    GameController.addScore(100);
                } else {
                    GameController.addScore(10);
                }
                return 1;
            } else {
                GameController.resetCombo();
                if (sound != null) sound.playSE(4);
                if (waveManager.isRecessActive()) handlePlayerDamage();
                return 0;
            }
        } catch (NumberFormatException ex) {
            GameController.resetCombo();
            return 0;
        }
    }
}
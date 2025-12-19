package backend.managers;

import backend.core.GameController;

public class WaveManager {

    // --- STATE VARIABLES ---
    private int currentWave = 1;
    private int maxWaves;
    private int miniBossWave;

    // --- SCALING VARIABLES ---
    private float spawnDelay = 2.0f;        // How many seconds between enemies
    private float moveSpeedMultiplier = 1.0f; // Multiplier for enemy speed

    // --- TIMERS ---
    private float waveTimeElapsed = 0;
    private float waveDuration = 15.0f;

    // --- RECESS LOGIC ---
    private boolean recessTriggered = false;
    private boolean recessCompleted = false;
    private float recessTimer = 0.0f;
    private final float RECESS_TIME = 8.0f;

    // --- EVENTS ---
    public boolean shouldTriggerRecess = false;
    public boolean shouldEndRecess = false;
    public boolean shouldSpawnBoss = false;
    public boolean isWaveFinished = false;

    // --- SETUP ---
    public void init(int difficulty) {
        if (GameController.isStoryMode) {
            int chapter = GameController.storyChapter;
            if (chapter == 1) { maxWaves = 5; miniBossWave = -1; }
            else if (chapter == 2) { maxWaves = 7; miniBossWave = 4; }
            else { maxWaves = 9; miniBossWave = 5; }
        } else {
            // ARCADE: Infinite waves
            maxWaves = 9999;
            miniBossWave = -1;
        }
        startWave(1);
    }

    public void startWave(int wave) {
        this.currentWave = wave;
        this.waveTimeElapsed = 0;

        // Reset boss flag at start of every wave
        this.shouldSpawnBoss = false;

        // --- 1. DURATION SCALING ---
        float rawDuration = 15.0f + (currentWave * 5.0f);
        this.waveDuration = Math.min(rawDuration, 60.0f);

        // --- 2. DIFFICULTY SCALING ---
        if (!GameController.isStoryMode) {
            // ARCADE SCALING
            this.spawnDelay = Math.max(0.5f, 2.0f - (currentWave * 0.08f));
            this.moveSpeedMultiplier = Math.min(2.5f, 1.0f + (currentWave * 0.05f));

            // [UPDATED] ARCADE BOSS SPAWN LOGIC
            // Only spawn the Boss every 5 waves (5, 10, 15...). No Mini Bosses.
            if (currentWave % 5 == 0) {
                shouldSpawnBoss = true;
            }
        } else {
            // STORY MODE SCALING
            this.spawnDelay = 2.0f;
            this.moveSpeedMultiplier = 1.0f;

            // Spawn boss at specific configured waves
            if (currentWave == miniBossWave || currentWave == maxWaves) {
                shouldSpawnBoss = true;
            }
        }

        // Reset Flags
        this.recessTriggered = false;
        this.recessCompleted = false;
        this.shouldTriggerRecess = false;
        this.shouldEndRecess = false;
        this.isWaveFinished = false;
    }

    public void forceRecess() {
        this.recessTriggered = true;
        this.recessCompleted = false;
        this.recessTimer = RECESS_TIME;

        this.shouldTriggerRecess = false;
        this.shouldEndRecess = false;
    }

    public void update(double deltaTime, boolean isBossActive, QuestionManager qm, GameRenderer renderer) {
        if (isBossActive) return;

        // 1. RECESS LOGIC
        if (recessTriggered) {
            recessTimer -= deltaTime;
            if (recessTimer <= 0) {
                recessTriggered = false;
                recessCompleted = true;
                shouldEndRecess = true;
            }
        }
        // 2. NORMAL WAVE LOGIC
        else {
            waveTimeElapsed += deltaTime;

            // Trigger Recess at 50% progress
            if (!recessCompleted && waveTimeElapsed >= (waveDuration * 0.5f)) {
                recessTriggered = true;
                recessTimer = RECESS_TIME;
                shouldTriggerRecess = true;

                if (qm != null && renderer != null) {
                    qm.triggerRecessExplosion(renderer);
                    renderer.triggerRecessUI(2.0f);
                    renderer.triggerShake(0.5f);
                }
            }

            // End of Wave
            if (waveTimeElapsed >= waveDuration) {
                isWaveFinished = true;
            }
        }
    }

    // --- GETTERS ---
    public int getCurrentWave() { return currentWave; }
    public int getMaxWaves() { return maxWaves; }
    public float getProgress() { return waveTimeElapsed; }
    public float getDuration() { return waveDuration; }
    public boolean isRecessActive() { return recessTriggered; }
    public float getRecessTimer() { return recessTimer; }

    // [UPDATED] Check logic for Mini Boss vs Final Boss
    public boolean isMiniBoss() {
        if (GameController.isStoryMode) {
            return currentWave == miniBossWave;
        } else {
            // Arcade Mode: Always FALSE. We removed Mini Bosses from Arcade.
            // Any boss that spawns is treated as the main Boss.
            return false;
        }
    }

    public float getSpawnDelay() { return spawnDelay; }
    public float getMoveSpeedMultiplier() { return moveSpeedMultiplier; }
}
package backend.core;

import backend.data.PlayerData;
import backend.data.SaveManager;

public class GameController {

    public static PlayerData player;

    // --- GLOBAL GAME STATE ---
    public static int score = 0;
    public static int hp = 100;
    public static Runnable onWrongAnswer;
    public static Runnable onCorrectAnswer;

    // --- GAME MODES & SETTINGS ---
    public static boolean isStoryMode = false;
    public static int storyChapter = 1;
    public static int currentDifficulty = 1; // 1 = Easy, 2 = Medium, 3 = Hard

    // --- PROGRESSION DATA (Unlocks) ---
    public static boolean easyCompleted = false;
    public static boolean midCompleted = false;

    // --- DEBUG / TESTING TOOLS ---
    public static boolean godMode = false;

    // --- COMBO SYSTEM VARIABLES ---
    public static int comboStreak = 0;
    public static boolean isComboActive = false;
    private static final int COMBO_THRESHOLD = 5;

    // ==========================================
    // 1. INITIALIZATION LOGIC
    // ==========================================

    public static void startArcade(int difficulty) {
        isStoryMode = false;
        currentDifficulty = difficulty;
        resetStats(difficulty, true);
    }

    public static void startStory() {
        isStoryMode = true;
        // Check if we have a saved chapter, otherwise start at 1
        if (player != null && player.currentChapter > 1) {
            storyChapter = player.currentChapter;
        } else {
            storyChapter = 1;
        }

        currentDifficulty = storyChapter; // Difficulty matches chapter in Story Mode
        resetStats(1, true);
    }

    private static void resetStats(int difficulty, boolean resetHP) {
        if (resetHP) {
            hp = 100;
            score = 0;
            resetCombo();
        }
    }

    // ==========================================
    // 2. CORE GAMEPLAY ACTIONS
    // ==========================================

    public static void addScore(int value) {
        if (onCorrectAnswer != null) {
            onCorrectAnswer.run();
        }
        if (isComboActive) score += value * 2;
        else score += value;
    }

    public static void takeDamage(int damage) {
        if (onWrongAnswer != null) {
            onWrongAnswer.run();
        }
        if (godMode) return;
        hp -= damage;
        if (hp < 0) hp = 0;
        resetCombo();
    }

    public static void heal(int amount) {
        hp += amount;
        if (hp > 100) hp = 100;
    }

    public static boolean checkLose() {
        return hp <= 0;
    }

    // ==========================================
    // 3. COMBO LOGIC
    // ==========================================

    public static void incrementCombo() {
        comboStreak++;
        if (comboStreak >= COMBO_THRESHOLD) isComboActive = true;
    }

    public static void resetCombo() {
        comboStreak = 0;
        isComboActive = false;
    }

    // ==========================================
    // 4. PROGRESSION & SAVE LOGIC
    // ==========================================
    public static void completeLevel() {
        // 1. Unlock logic based on what was just beaten
        unlockProgress();

        // 2. Update the PlayerData object and Save to File
        syncAndSave();
    }
    public static void nextChapter() {
        // 1. Unlock the next difficulty BEFORE moving on
        unlockProgress();

        // 2. Advance Logic
        if (storyChapter < 3) {
            storyChapter++;

            // Set difficulty based on new chapter
            if (storyChapter == 2) {
                currentDifficulty = 2;
            } else if (storyChapter == 3) {
                currentDifficulty = 3;
            }

            // Note: We do NOT reset HP/Score between chapters for continuity
        }

        // 3. Save progress immediately so the unlock persists
        syncAndSave();
    }
    private static void unlockProgress() {
        // If you just finished Easy (Diff 1) -> Unlock Medium
        if (currentDifficulty == 1) {
            easyCompleted = true;
            System.out.println(" [SYSTEM] UNLOCKED: Medium Difficulty");
        }
        // If you just finished Medium (Diff 2) -> Unlock Hard
        else if (currentDifficulty == 2) {
            midCompleted = true;
            System.out.println(" [SYSTEM] UNLOCKED: Hard Difficulty");
        }
    }

    /**
     * [CRITICAL] Synchronizes the live game state with the PlayerData object
     * and writes it to the save file.
     */
    public static void syncAndSave() {
        if (player != null) {
            // 1. Update PlayerData with Live Variables
            player.currentChapter = storyChapter;
            player.easyCompleted = easyCompleted;
            player.midCompleted = midCompleted;

            // 2. Save the Object
            SaveManager.saveGame(player);

        }
    }
}
package backend.utils;

import java.awt.Color;

public class GameConstants {

    // --- WINDOW SETTINGS ---
    public static final String GAME_TITLE = "Cale's Math Game";
    public static final int SCREEN_WIDTH = 960;
    public static final int SCREEN_HEIGHT = 540;

    // --- UI DIMENSIONS ---
    public static final int HUD_HEIGHT = 60;
    public static final int INPUT_HEIGHT = 80;

    // The actual playable area height (Screen - HUD - Input)
    public static final int GAME_AREA_HEIGHT = SCREEN_HEIGHT - HUD_HEIGHT - INPUT_HEIGHT; // 400px

    // --- GAMEPLAY SETTINGS ---
    public static final int QUESTION_WIDTH = 160;
    public static final int QUESTION_HEIGHT = 50;

    // Spawning
    public static final int SPAWN_X_START = SCREEN_WIDTH; // Start exactly off-screen on the right
    public static final int SPAWN_Y_MIN = 20;
    // Calculate max Y so questions don't overlap the input bar
    public static final int SPAWN_Y_MAX = GAME_AREA_HEIGHT - QUESTION_HEIGHT - 20;

    // Colors (Centralized!)
    public static final Color COLOR_BG_HUD = new Color(50, 50, 50);
    public static final Color COLOR_BG_INPUT = Color.DARK_GRAY;
    public static final Color COLOR_HEALER = new Color(50, 205, 50); // Lime Green
    public static final Color COLOR_ENEMY = Color.RED;
}
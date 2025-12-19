package backend.core;

/*
 * =====================================================================
 * TITLE: Game Screen Listener (Interface)
 * DESCRIPTION:
 * This acts as the bridge between the UI Panels (Menu, Game, Countdown)
 * and the MainFrame. It allows panels to send commands like "Start Game"
 * without needing to know how the MainFrame works.
 * =====================================================================
 */
public interface GameScreenListener {

    // Command to switch screens (e.g., "LAUNCH", "PLAY_WINDOW")
    void switchScreen(String screenName);

    // Command to Initialize the game state and show the Countdown
    void startGame(int difficulty, boolean isStory);

    // Added this method so Countdown & GameLevelBase can trigger the actual level start
    void startGameLevel();

}
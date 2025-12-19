package main;

import backend.core.GameController;
import backend.core.GameScreenListener;
import backend.managers.SoundManager;

// --- UI Imports ---
import ui.levels.GameLevelBase;
import ui.menus.LaunchPage;
import ui.menus.PlayWindow;
import ui.menus.Countdown;
import ui.levels.EasyLevel;
import ui.levels.MidLevel;
import ui.levels.HardLevel;
import ui.menus.OptionsPage; // Added import for OptionsPage

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame implements GameScreenListener {

    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel();

    // --- SHARED SOUND MANAGER ---
    private SoundManager soundManager = new SoundManager();

    // --- SCREEN CONSTANTS ---
    public static final String LAUNCH = "LAUNCH";
    public static final String PLAY_WINDOW = "PLAY_WINDOW";
    public static final String COUNTDOWN = "COUNTDOWN";
    public static final String GAME = "GAME";
    public static final String OPTIONS_WINDOW = "OPTIONS_WINDOW";

    public MainFrame() {
        setTitle("Cale's Math Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        mainPanel.setLayout(cardLayout);
        mainPanel.setPreferredSize(new Dimension(960, 540));
        this.add(mainPanel);

        // --- LOAD PERSISTED VOLUME ---
        if (GameController.player != null) {
            soundManager.loadVolumeFromPlayer(GameController.player); // Fixed: Load persisted volume
        }

        mainPanel.add(new LaunchPage(this, soundManager), LAUNCH);

        // --- Initialize PlayWindow ---
        PlayWindow playWindow = new PlayWindow(this);
        playWindow.setSoundManager(soundManager);
        mainPanel.add(playWindow, PLAY_WINDOW);

        // --- Initialize OptionsPage ---
        mainPanel.add(new OptionsPage(this, soundManager), OPTIONS_WINDOW);

        cardLayout.show(mainPanel, LAUNCH);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // --- AUDIO HELPERS ---
    public boolean isMusicPlaying() {
        return soundManager != null && soundManager.isPlaying();
    }


    public SoundManager getSoundManager() {
        return soundManager;
    }

    public void stopBgSound() {
        if (soundManager != null) soundManager.stopMusic();
    }

    // --- NAVIGATION & LOGIC ---

    @Override
    public void switchScreen(String screenName) {

        if (screenName.equals(PLAY_WINDOW)) {
            removeOldComponent(PLAY_WINDOW);
            PlayWindow newPlayWindow = new PlayWindow(this);
            newPlayWindow.setSoundManager(soundManager);
            mainPanel.add(newPlayWindow, PLAY_WINDOW);
        }
        if ((screenName.equals(LAUNCH) || screenName.equals(PLAY_WINDOW))
            && soundManager.isMusicEnabled()
            && !soundManager.isPlaying()) {

            soundManager.playMusic(0);
        }

        cardLayout.show(mainPanel, screenName);
        mainPanel.requestFocusInWindow();
    }

    @Override
    public void startGame(int difficulty, boolean isStory) {
        if (isStory) GameController.startStory();
        else GameController.startArcade(difficulty);

        Countdown countdownPanel = new Countdown(difficulty, isStory, this, soundManager);
        removeOldComponent(COUNTDOWN);
        mainPanel.add(countdownPanel, COUNTDOWN);

        cardLayout.show(mainPanel, COUNTDOWN);
        countdownPanel.requestFocusInWindow();
    }

    @Override
    public void startGameLevel() {
        removeOldComponent(GAME);

        GameLevelBase gameLevel;
        int currentDiff = GameController.currentDifficulty;

        int musicIndex = 0;
        if (currentDiff == 1) {
            gameLevel = new EasyLevel(this);
            musicIndex = 2;
        } else if (currentDiff == 2) {
            gameLevel = new MidLevel(this);
            musicIndex = 2;
        } else {
            gameLevel = new HardLevel(this);
            musicIndex = 2;
        }
        gameLevel.setSoundManager(this.getSoundManager());

        if (soundManager.isMusicEnabled() && !soundManager.isPlaying()) {
            soundManager.playMusic(musicIndex);
        }

        mainPanel.add(gameLevel, GAME);
        cardLayout.show(mainPanel, GAME);
        gameLevel.requestFocusInWindow();
    }

    private void removeOldComponent(String name) {
        for (Component comp : mainPanel.getComponents()) {
            if (name.equals(PLAY_WINDOW) && comp instanceof PlayWindow) {
                mainPanel.remove(comp); break;
            }
            if (name.equals(COUNTDOWN) && comp instanceof Countdown) {
                mainPanel.remove(comp); break;
            }
            if (name.equals(GAME) && (comp instanceof GameLevelBase)) {
                mainPanel.remove(comp); break;
            }
        }
    }
}
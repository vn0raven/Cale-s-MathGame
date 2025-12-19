package ui.levels;

import backend.core.GameController;
import backend.core.GameScreenListener;
import backend.core.LevelController;
import backend.managers.*;
import backend.utils.GameConstants;
import ui.components.GameHUD;
import ui.components.OverlayManager;

import javax.swing.*;
import java.awt.*;

public abstract class GameLevelBase extends JPanel {

    protected LevelController controller;
    protected GameHUD hud;
    protected JLayeredPane layeredPane;
    protected JTextField inputField;
    protected JPanel gamePanel;
    protected OverlayManager overlayManager;
    protected GameScreenListener listener;
    protected SoundManager sound;
    protected boolean isPaused = false;

    public GameLevelBase(int difficulty, GameScreenListener listener) {
        this.listener = listener;

        // 1. Setup UI Layout
        this.setLayout(new BorderLayout());
        this.setPreferredSize(new Dimension(GameConstants.SCREEN_WIDTH, GameConstants.SCREEN_HEIGHT));

        layeredPane = new JLayeredPane();
        layeredPane.setPreferredSize(new Dimension(GameConstants.SCREEN_WIDTH, GameConstants.SCREEN_HEIGHT));
        this.add(layeredPane, BorderLayout.CENTER);

        overlayManager = new OverlayManager(layeredPane);

        // 2. Initialize Controller
        this.controller = new LevelController(
                difficulty,
                // Lambda runs every frame (60 FPS)
                () -> {
                    repaint();    // Draw graphics
                    updateHUD();  // Update UI
                },
                this::finishChapter,
                this::showLoseScreen
        );

        // 3. Setup HUD
        hud = new GameHUD(this::togglePause, null);
        hud.setWaveManager(controller.waveManager);
        layeredPane.add(hud, JLayeredPane.PALETTE_LAYER);

        setupInputPanel();
        setupGamePanel();

        SwingUtilities.invokeLater(() -> inputField.requestFocusInWindow());

        // 4. Start the Engine
        controller.start();
    }

    // Helper to sync the UI with the Controller data every frame
    private void updateHUD() {
        if (hud != null && controller != null) {
            hud.updateProgress(
                    (int) controller.waveManager.getProgress(),
                    (int) controller.waveManager.getDuration()
            );
            hud.updateStatus();
        }
    }

    public void setSoundManager(SoundManager sound) {
        this.sound = sound;
        controller.sound = sound;
        if (hud != null) hud.setSoundManager(sound);
    }

    private void setupInputPanel() {
        JPanel inputPanel = new JPanel();
        inputPanel.setBounds(0, GameConstants.SCREEN_HEIGHT - GameConstants.INPUT_HEIGHT, GameConstants.SCREEN_WIDTH, GameConstants.INPUT_HEIGHT);
        inputPanel.setBackground(GameConstants.COLOR_BG_INPUT);
        inputPanel.setLayout(null);
        layeredPane.add(inputPanel, JLayeredPane.PALETTE_LAYER);

        inputField = new JTextField();
        int boxWidth = 200;
        int boxX = (GameConstants.SCREEN_WIDTH - boxWidth) / 2;
        inputField.setBounds(boxX, 20, boxWidth, 40);
        inputField.setFont(new Font("Arial", Font.BOLD, 20));
        inputField.setHorizontalAlignment(JTextField.CENTER);
        inputField.addActionListener(e -> checkAnswer());
        inputPanel.add(inputField);
    }

    private void setupGamePanel() {
        gamePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawGame(g);
            }
        };
        gamePanel.setBounds(0, GameConstants.HUD_HEIGHT, GameConstants.SCREEN_WIDTH, GameConstants.GAME_AREA_HEIGHT);
        gamePanel.setOpaque(true);
        layeredPane.add(gamePanel, JLayeredPane.DEFAULT_LAYER);
    }

    private void drawGame(Graphics g) {
        if(controller != null && controller.renderer != null) {
            controller.renderer.draw(
                    g,
                    controller.student,
                    controller.questionManager,
                    controller.waveManager,
                    false, false,
                    getWidth(), getHeight()
            );
        }
    }

    // --- INPUT HANDLING ---

    private void checkAnswer() {
        if(isPaused) return;
        String raw = inputField.getText().trim();

        int result = controller.processInput(raw, hud, inputField);

        if (result == 1) flashInput(Color.WHITE);
        else if (result == 0) flashInput(Color.PINK);
        else if (result == -1) flashInput(Color.RED);

        updateHUD();

        inputField.setText("");
        inputField.requestFocusInWindow();
    }

    private void flashInput(Color c) {
        inputField.setBackground(c);
        Timer t = new Timer(200, e -> inputField.setBackground(Color.WHITE));
        t.setRepeats(false);
        t.start();
    }

    // --- TRANSITIONS ---

    private void togglePause() {
        if (sound != null) sound.buttonClick();

        if (isPaused) {
            isPaused = false;
            controller.setPaused(false);
            overlayManager.hide();
            inputField.setEditable(true);
            inputField.requestFocusInWindow();

            if (sound != null && sound.isMusicEnabled()) {
                sound.playMusic(GameController.currentDifficulty == 1 ? 2 : 2);
            }

        } else {
            isPaused = true;
            controller.setPaused(true);
            inputField.setEditable(false);

            if (sound != null) sound.stopMusic();

            overlayManager.show(
                    "PAUSED", "RESUME",
                    this::togglePause,
                    () -> {
                        if (sound != null) sound.buttonClick();
                        listener.switchScreen("LAUNCH");
                    }
            );
        }
    }

    private void finishChapter() {
        if (sound != null) sound.stopMusic();

        if (GameController.storyChapter >= 3) {
            // completeLevel() inside GameController now handles the saving.
            GameController.completeLevel();

            if (sound != null) sound.playSE(6);

            overlayManager.show("GAME COMPLETED!", "MAIN MENU",
                    () -> {
                        if (sound != null) sound.buttonClick();
                        listener.switchScreen("LAUNCH");
                    },
                    () -> listener.switchScreen("LAUNCH"));
        } else {
            // nextChapter() inside GameController now handles the saving.
            GameController.nextChapter();

            if (sound != null) sound.playSE(6);

            overlayManager.show("CHAPTER CLEAR", "NEXT CHAPTER",
                    () -> {
                        if (sound != null) sound.buttonClick();
                        listener.startGameLevel();
                    },
                    () -> listener.switchScreen("LAUNCH"));
        }
    }

    private void showLoseScreen() {
        if (!GameController.isStoryMode && GameController.score > 0) {

            // 1. Get the name from the Global Player Data
            String playerName = "Student"; // fallback
            if (GameController.player != null && GameController.player.playerName != null) {
                playerName = GameController.player.playerName;
            }

            // 2. Submit Score automatically
            LeaderboardManager.submitScore(
                    GameController.currentDifficulty,
                    playerName,
                    GameController.score
            );

            System.out.println(" [SYSTEM] Saved Score for " + playerName + ": " + GameController.score);
        }

        overlayManager.show("GAME OVER", "RETRY",
                () -> {
                    if (sound != null) sound.buttonClick();
                    GameController.hp = 100;
                    GameController.resetCombo();
                    int diff = GameController.currentDifficulty;
                    boolean story = GameController.isStoryMode;
                    listener.startGame(diff, story);
                },
                () -> listener.switchScreen("LAUNCH"));
    }

    // --- BACKGROUND ---

    protected void setScrollingBackground(Image img1, Image img2) {
        try {
            BackgroundPanel bgPanel = new BackgroundPanel(img1, img2);
            if (gamePanel != null) layeredPane.remove(gamePanel);
            gamePanel = bgPanel;
            layeredPane.add(gamePanel, JLayeredPane.DEFAULT_LAYER);
            layeredPane.revalidate();
            layeredPane.repaint();
        } catch (Exception e) {
            System.out.println("Error setting background: " + e.getMessage());
        }
    }

    protected class BackgroundPanel extends JPanel {
        private Image bg1, bg2;
        private int x1 = 0, x2;
        private int speed = 2;

        public BackgroundPanel(Image img1, Image img2) {
            this.setBounds(0, GameConstants.HUD_HEIGHT, GameConstants.SCREEN_WIDTH, GameConstants.GAME_AREA_HEIGHT);
            this.setOpaque(true);

            this.bg1 = img1;
            this.bg2 = img2;

            x2 = getWidth();

            new Timer(16, e -> {
                if (!isPaused) {
                    x1 -= speed;
                    x2 -= speed;
                    int w = getWidth();
                    if (x1 <= -w) x1 = x2 + w;
                    if (x2 <= -w) x2 = x1 + w;
                    repaint();
                }
            }).start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (bg1 != null) g.drawImage(bg1, x1, 0, getWidth(), getHeight(), null);
            else { g.setColor(Color.GRAY); g.fillRect(x1, 0, getWidth(), getHeight()); }

            if (bg2 != null) g.drawImage(bg2, x2, 0, getWidth(), getHeight(), null);
            else { g.setColor(Color.DARK_GRAY); g.fillRect(x2, 0, getWidth(), getHeight()); }

            drawGame(g);
        }
    }
}
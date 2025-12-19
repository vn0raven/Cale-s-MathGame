package ui.components;

import backend.core.GameController;
import backend.managers.WaveManager;
import backend.utils.GameConstants;
import backend.managers.SoundManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GameHUD extends JPanel {

    // --- UI COMPONENTS ---
    private JLabel scoreLabel;
    private JButton pauseButton;
    private JPanel heartsPanel;
    private HeartIcon[] hearts = new HeartIcon[5];

    // --- STATE ---
    private boolean locked = false;
    private SoundManager sound;
    private WaveManager waveManager;

    // --- DRAWING FLAGS ---
    private boolean isBossActive = false;
    private boolean cheatInfiniteBoss = false;

    // --- CONSTANTS ---
    private final int BAR_WIDTH = 300;
    private final int BAR_HEIGHT = 15;

    public GameHUD(Runnable pauseAction, SoundManager sound) {
        this.sound = sound;
        this.setLayout(null);

        // 1. Setup Panel
        this.setBounds(0, 0, GameConstants.SCREEN_WIDTH, GameConstants.HUD_HEIGHT);
        this.setBackground(GameConstants.COLOR_BG_HUD);

        // 2. Setup Hearts (Health Display)
        heartsPanel = new JPanel();
        heartsPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));
        heartsPanel.setOpaque(false);
        heartsPanel.setBounds(20, 10, 200, 40);

        for (int i = 0; i < 5; i++) {
            hearts[i] = new HeartIcon(25, Color.RED);
            heartsPanel.add(hearts[i]);
        }
        this.add(heartsPanel);
        updateHearts(); // Initial draw

        // 3. Setup Score Label
        scoreLabel = new JLabel("Score: " + GameController.score);
        scoreLabel.setForeground(Color.WHITE);
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 18));
        scoreLabel.setBounds(200, 18, 150, 30);
        this.add(scoreLabel);

        // 4. Setup Pause Button
        setupPauseButton(pauseAction);
    }

    private void setupPauseButton(Runnable pauseAction) {
        int btnWidth = 80;
        int margin = 40;
        int btnX = GameConstants.SCREEN_WIDTH - btnWidth - margin;

        // Load Images
        ImageIcon pauseNormal = new ImageIcon(getClass().getResource("/resources/Backgrounds/pauseBtn.png"));
        ImageIcon pauseHover = new ImageIcon(getClass().getResource("/resources/Backgrounds/PauseHover.png"));

        pauseButton = new JButton(pauseNormal);
        pauseButton.setBounds(btnX, 10, btnWidth, 40);
        pauseButton.setFocusable(false);
        pauseButton.setBorderPainted(false);
        pauseButton.setContentAreaFilled(false);
        pauseButton.setFocusPainted(false);
        pauseButton.setOpaque(false);

        // Actions
        pauseButton.addActionListener(e -> {
            if (sound != null) sound.buttonClick();
            pauseAction.run();
        });

        // Hover Effect
        pauseButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { pauseButton.setIcon(pauseHover); }
            @Override
            public void mouseExited(MouseEvent e) { pauseButton.setIcon(pauseNormal); }
        });

        this.add(pauseButton);
    }

    // ========================================================
    //  CUSTOM DRAWING (Wave Bar, Boss Text, Recess Timer)
    // ========================================================

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // Draws the background color

        if (waveManager == null) return;

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int centerX = getWidth() / 2;
        int barY = 40;

        // 1. DETERMINE TEXT & COLOR
        String headerText;
        Color headerColor;

        if (waveManager.isRecessActive()) {
            // RECESS MODE: Yellow Text
            headerText = "RECESS TIME: " + (int)waveManager.getRecessTimer();
            headerColor = Color.YELLOW;
        }
        else if (isBossActive) {
            // BOSS MODE: Red Text
            headerText = cheatInfiniteBoss ? "DEBUG BOSS MODE" : "BOSS BATTLE!";
            headerColor = Color.RED;
        }
        else {
            // NORMAL WAVE: White Text
            headerText = GameController.isStoryMode
                    ? "WAVE " + waveManager.getCurrentWave() + " / " + waveManager.getMaxWaves()
                    : "ARCADE WAVE " + waveManager.getCurrentWave();
            headerColor = Color.WHITE;
        }

        // 2. DRAW TEXT
        g2d.setColor(headerColor);
        g2d.setFont(new Font("Arial", Font.BOLD, 22));
        FontMetrics fm = g2d.getFontMetrics();
        int textW = fm.stringWidth(headerText);
        // Center text above the bar
        g2d.drawString(headerText, centerX - (textW / 2), 30);

        // 3. DRAW PROGRESS BAR
        drawProgressBar(g2d, centerX, barY);
    }

    private void drawProgressBar(Graphics2D g2d, int centerX, int y) {
        g2d.setColor(Color.BLUE);

        float duration = waveManager.getDuration();
        if (duration <= 0) duration = 1;

        // Calculate Progress (0.0 to 1.0)
        float progressPct = waveManager.getProgress() / duration;
        int currentWidth = (int)(progressPct * BAR_WIDTH);
        if (currentWidth > BAR_WIDTH) currentWidth = BAR_WIDTH;

        // Override Bar Color/Size for Special States
        if (waveManager.isRecessActive()) {
            g2d.setColor(Color.YELLOW);
            currentWidth = BAR_WIDTH; // Recess bar stays full (or you can calculate countdown)
        } else if (isBossActive || cheatInfiniteBoss) {
            g2d.setColor(Color.RED);
            currentWidth = BAR_WIDTH; // Boss bar stays full
        }

        int barX = centerX - (BAR_WIDTH / 2);

        // Fill Bar
        g2d.fillRect(barX, y, currentWidth, BAR_HEIGHT);

        // Border Outline
        g2d.setColor(Color.WHITE);
        g2d.drawRect(barX, y, BAR_WIDTH, BAR_HEIGHT);
    }

    // ========================================================
    //  DATA UPDATES
    // ========================================================

    public void setSoundManager(SoundManager sound) { this.sound = sound; }

    public void setWaveManager(WaveManager waveManager) {
        this.waveManager = waveManager;
        repaint();
    }

    public void updateBossStatus(boolean isActive, boolean isInfinite) {
        this.isBossActive = isActive;
        this.cheatInfiniteBoss = isInfinite;
    }

    public void updateHearts() {
        if (locked) return;

        int hp = GameController.hp;
        // Logic: 20 HP = 1 Heart. Max 100 HP = 5 Hearts.
        int fullHearts = hp / 20;
        int remainder = hp % 20;

        for (int i = 0; i < 5; i++) {
            if (i < fullHearts) {
                hearts[i].setForeground(Color.RED); // Full Red
            } else if (i == fullHearts && remainder > 0) {
                hearts[i].setForeground(new Color(223, 115, 115)); // Faded Red (Partial)
            } else {
                hearts[i].setForeground(Color.GRAY); // Empty
            }
            hearts[i].repaint();
        }
    }

    public void updateStatus() {
        if (locked) return;
        updateHearts();
        scoreLabel.setText("Score: " + GameController.score);
        repaint(); // Trigger paintComponent to update the bar/text
    }

    // Called by GameLevelBase to force a repaint of the bar
    public void updateProgress(int current, int max) {
        repaint();
    }

    public void lock() { locked = true; }
    public void unlock() { locked = false; }
}
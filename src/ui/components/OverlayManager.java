package ui.components;

import backend.managers.AssetLoader;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class OverlayManager {

    private JPanel overlayPanel;
    private JLabel titleLabel;
    private JButton actionBtn;
    private JButton quitBtn;

    // --- IMAGES (Loaded via AssetLoader) ---
    private ImageIcon pauseIcon, chapterIcon, stageClearIcon, gameOverIcon;
    private ImageIcon menuIcon, menuHover;
    private ImageIcon retryIcon, retryHover, resumeIcon, resumeHover, nextIcon, nextHover;

    // Backgrounds
    private Image pauseBg, chapterClearBg, gameOverBg, completeBg;
    private Image currentBg;

    private enum OverlayType {
        PAUSED,
        LOSE,
        CHAPTER_CLEAR,
        COMPLETED
    }
    private OverlayType currentOverlay;

    public OverlayManager(JLayeredPane layeredPane) {
        // 1. Initialize Assets from AssetLoader
        initAssets();

        // 2. Create the Panel
        overlayPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (currentBg != null) {
                    g.drawImage(currentBg, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        overlayPanel.setBounds(0, 0, 960, 540);
        overlayPanel.setLayout(null);
        overlayPanel.setVisible(false); // Hidden by default
        overlayPanel.setOpaque(false);

        // 3. Title Label
        titleLabel = new JLabel(pauseIcon, SwingConstants.CENTER);
        titleLabel.setOpaque(false);
        titleLabel.setBounds(0, 150, 960, 80);
        overlayPanel.add(titleLabel);

        // 4. Action Button (Resume / Retry / Next)
        actionBtn = new JButton(resumeIcon);
        actionBtn.setBounds(380, 260, 200, 60);
        setupButtonStyle(actionBtn);

        actionBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (currentOverlay == OverlayType.PAUSED) {
                    actionBtn.setIcon(resumeHover);
                } else if (currentOverlay == OverlayType.LOSE) {
                    actionBtn.setIcon(retryHover);
                } else if (currentOverlay == OverlayType.CHAPTER_CLEAR || currentOverlay == OverlayType.COMPLETED) {
                    actionBtn.setIcon(nextHover);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (currentOverlay == OverlayType.PAUSED) {
                    actionBtn.setIcon(resumeIcon);
                } else if (currentOverlay == OverlayType.LOSE) {
                    actionBtn.setIcon(retryIcon);
                } else if (currentOverlay == OverlayType.CHAPTER_CLEAR || currentOverlay == OverlayType.COMPLETED) {
                    actionBtn.setIcon(nextIcon);
                }
            }
        });
        overlayPanel.add(actionBtn);

        // 5. Quit Button (Menu)
        quitBtn = new JButton(menuIcon);
        quitBtn.setBounds(380, 340, 200, 60);
        setupButtonStyle(quitBtn);

        quitBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                quitBtn.setIcon(menuHover);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                quitBtn.setIcon(menuIcon);
            }
        });
        overlayPanel.add(quitBtn);

        // 6. Add to LayeredPane
        layeredPane.add(overlayPanel, JLayeredPane.MODAL_LAYER);
    }

    private void initAssets() {
        // Convert Images from AssetLoader to ImageIcons for Swing
        pauseIcon      = new ImageIcon(AssetLoader.gifPaused);
        chapterIcon    = new ImageIcon(AssetLoader.iconChapter); // or gifPaused based on logic
        stageClearIcon = new ImageIcon(AssetLoader.gifWinner);   // "wimmer.gif"
        gameOverIcon   = new ImageIcon(AssetLoader.gifGameOver); // "over.gif"

        menuIcon       = new ImageIcon(AssetLoader.btnMenu);
        menuHover      = new ImageIcon(AssetLoader.btnMenuHover);

        retryIcon      = new ImageIcon(AssetLoader.btnRetry);
        retryHover     = new ImageIcon(AssetLoader.btnRetryHover);

        resumeIcon     = new ImageIcon(AssetLoader.btnResume);
        resumeHover    = new ImageIcon(AssetLoader.btnResumeHover);

        nextIcon       = new ImageIcon(AssetLoader.btnNext);
        nextHover      = new ImageIcon(AssetLoader.btnNextHover);

        // Backgrounds
        pauseBg        = AssetLoader.bgPauseMenu;
        chapterClearBg = AssetLoader.bgPauseMenu; // Reusing pause bg for chapter clear
        gameOverBg     = AssetLoader.bgLoseScreen;
        completeBg     = AssetLoader.bgStageClear;
    }

    private void setupButtonStyle(JButton btn) {
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
    }

    public void show(String title, String btnText, Runnable onAction, Runnable onQuit) {
        // Remove old listeners to prevent stacking
        for (var l : actionBtn.getActionListeners()) actionBtn.removeActionListener(l);
        for (var l : quitBtn.getActionListeners()) quitBtn.removeActionListener(l);

        switch (title.toUpperCase()) {
            case "PAUSED" -> {
                titleLabel.setIcon(pauseIcon);
                currentOverlay = OverlayType.PAUSED;
                actionBtn.setIcon(resumeIcon);
                currentBg = pauseBg;
            }
            case "GAME OVER" -> {
                titleLabel.setIcon(gameOverIcon);
                currentOverlay = OverlayType.LOSE;
                actionBtn.setIcon(retryIcon);
                currentBg = gameOverBg;
            }
            case "CHAPTER CLEAR" -> {
                titleLabel.setIcon(stageClearIcon);
                currentOverlay = OverlayType.CHAPTER_CLEAR;
                actionBtn.setIcon(nextIcon);
                currentBg = chapterClearBg;
            }
            case "GAME COMPLETED!" -> {
                titleLabel.setIcon(chapterIcon);
                currentOverlay = OverlayType.COMPLETED;
                actionBtn.setIcon(nextIcon);
                currentBg = completeBg;
            }
            default -> {
                titleLabel.setIcon(null);
                currentBg = null;
            }
        }

        titleLabel.setText(""); // Using icons instead of text

        actionBtn.addActionListener(e -> {
            hide();
            onAction.run();
        });

        quitBtn.addActionListener(e -> {
            hide();
            onQuit.run();
        });

        overlayPanel.setVisible(true);
        overlayPanel.repaint();
        overlayPanel.setOpaque(true);
    }

    public void hide() {
        overlayPanel.setVisible(false);
    }

    public boolean isVisible() {
        return overlayPanel.isVisible();
    }
}
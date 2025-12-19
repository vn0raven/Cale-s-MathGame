package ui.menus;

import backend.core.GameController;
import backend.core.GameScreenListener;
import backend.managers.AssetLoader;
import backend.managers.SoundManager;
import ui.components.LeaderboardPanel; // [IMPORT LEADERBOARD]

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class PlayWindow extends JPanel implements ActionListener {

    private GameScreenListener listener;
    private SoundManager sound;

    // UI Components
    private JButton storyButton, easyButton, midButton, hardButton, backButton;
    private Image backgroundImage;
    private ImageIcon modeIcon;

    public PlayWindow(GameScreenListener listener) {
        this.listener = listener;

        // --- 1. SETUP PANEL ---
        this.setLayout(null);
        this.setPreferredSize(new Dimension(960, 540));

        backgroundImage = AssetLoader.bgPlayWindow;

        modeIcon = new ImageIcon(AssetLoader.gifSelectMode);

        // --- 2. TITLE ---
        JLabel title = new JLabel(" ", SwingConstants.CENTER);
        title.setBounds(0, 40, 960, 130); // Adjusted height slightly for better layout
        title.setIcon(modeIcon);
        this.add(title);

        // --- 3. LEADERBOARD PANEL (RIGHT SIDE) ---
        // Placing it to the right of the buttons
        LeaderboardPanel leaderboard = new LeaderboardPanel();
        leaderboard.setBounds(660, 160, 250, 350);
        this.add(leaderboard);

        // --- 4. BUTTONS (CENTER-LEFT) ---

        // STORY MODE
        ImageIcon storyNormal = new ImageIcon(AssetLoader.btnStory);
        ImageIcon storyHover  = new ImageIcon(AssetLoader.btnStoryHover);
        storyButton = createStyledButton(storyNormal, 355, 190, 250, 65);
        addHoverEffect(storyButton, storyNormal, storyHover);
        this.add(storyButton);

        // ARCADE: EASY
        ImageIcon easyNormal = new ImageIcon(AssetLoader.btnEasy);
        ImageIcon easyHover  = new ImageIcon(AssetLoader.btnEasyHover);
        easyButton = createStyledButton(easyNormal, 355, 270, 250, 65);
        addHoverEffect(easyButton, easyNormal, easyHover);
        this.add(easyButton);

        // ARCADE: MID
        ImageIcon midNormal = new ImageIcon(AssetLoader.btnMid);
        ImageIcon midHover  = new ImageIcon(AssetLoader.btnMidHover);
        midButton = createStyledButton(midNormal, 355, 350, 250, 65);
        addHoverEffect(midButton, midNormal, midHover);

        // Lock Logic
        if (!GameController.easyCompleted) {
            midButton.setEnabled(false);
            midButton.setToolTipText("Unlock by beating Easy difficulty");
        }
        this.add(midButton);

        // ARCADE: HARD
        ImageIcon hardNormal = new ImageIcon(AssetLoader.btnHard);
        ImageIcon hardHover  = new ImageIcon(AssetLoader.btnHardHover);
        hardButton = createStyledButton(hardNormal, 355, 430, 250, 65);
        addHoverEffect(hardButton, hardNormal, hardHover);

        // Lock Logic
        if (!GameController.midCompleted) {
            hardButton.setEnabled(false);
            hardButton.setToolTipText("Unlock by beating Medium difficulty");
        }
        this.add(hardButton);

        // --- 5. BACK BUTTON ---
        ImageIcon backNormal = new ImageIcon(AssetLoader.btnBack);
        ImageIcon backHover  = new ImageIcon(AssetLoader.btnBackHover);
        backButton = createStyledButton(backNormal, 20, 20, 100, 40);
        addHoverEffect(backButton, backNormal, backHover);
        this.add(backButton);
    }

    // --- HELPER METHODS ---

    private JButton createStyledButton(ImageIcon icon, int x, int y, int w, int h) {
        JButton btn = new JButton(icon);
        btn.setBounds(x, y, w, h);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.addActionListener(this);
        return btn;
    }

    private void addHoverEffect(JButton btn, ImageIcon normal, ImageIcon hover) {
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn.isEnabled()) btn.setIcon(hover);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (btn.isEnabled()) btn.setIcon(normal);
            }
        });
    }

    public void setSoundManager(SoundManager sound) {
        this.sound = sound;
    }

    // --- ACTIONS ---

    @Override
    public void actionPerformed(ActionEvent e) {
        if (sound != null) sound.buttonClick();

        if (e.getSource() == backButton) {
            listener.switchScreen("LAUNCH");
        }
        else if (e.getSource() == storyButton) {
            listener.startGame(1, true);
        }
        else if (e.getSource() == easyButton) {
            listener.startGame(1, false);
        }
        else if (e.getSource() == midButton) {
            listener.startGame(2, false);
        }
        else if (e.getSource() == hardButton) {
            listener.startGame(3, false);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        } else {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}
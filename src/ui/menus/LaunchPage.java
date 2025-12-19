package ui.menus;

import backend.core.GameScreenListener;
import backend.managers.AssetLoader; // [IMPORT]
import backend.managers.SoundManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class LaunchPage extends JPanel implements ActionListener {

    private GameScreenListener listener;
    private JButton playButton, quitButton, optionsButton;
    private Image backgroundImage;
    private boolean musicPlays = true;
    private SoundManager sound;

    public LaunchPage(GameScreenListener listener, SoundManager sound) {
        this.listener = listener;
        this.sound = sound;

        if (sound.isMusicEnabled()) {
            playMusic(0);
        }

        // Setup JPanel
        this.setLayout(null);
        this.setPreferredSize(new Dimension(960, 540));

        backgroundImage = AssetLoader.bgLaunch;

        ImageIcon caleMath = new ImageIcon(AssetLoader.gifTitle);
        JLabel title = new JLabel(caleMath);
        title.setBounds(0, 100, 960, 100);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setOpaque(false);
        this.add(title);

        // --- PLAY BUTTON ---
        ImageIcon playNormal = new ImageIcon(AssetLoader.btnPlay);
        ImageIcon playHover  = new ImageIcon(AssetLoader.btnPlayHover);

        playButton = new JButton(playNormal);
        playButton.setBounds(380, 250, 200, 90);
        setupButtonStyle(playButton, playNormal, playHover);
        this.add(playButton);

        // --- OPTIONS BUTTON ---
        ImageIcon optionsNormal = new ImageIcon(AssetLoader.btnOption);
        ImageIcon optionsHover  = new ImageIcon(AssetLoader.btnOptionHover);

        optionsButton = new JButton(optionsNormal);
        optionsButton.setBounds(380, 340, 200, 90);
        setupButtonStyle(optionsButton, optionsNormal, optionsHover);
        this.add(optionsButton);

        // --- QUIT BUTTON ---
        ImageIcon quitNormal = new ImageIcon(AssetLoader.btnExit);
        ImageIcon quitHover  = new ImageIcon(AssetLoader.btnExitHover);

        quitButton = new JButton(quitNormal);
        quitButton.setBounds(380, 430, 200, 90);
        setupButtonStyle(quitButton, quitNormal, quitHover);
        this.add(quitButton);

        // --- SOUNDS ---
        addButtonSound(playButton, () -> listener.switchScreen("PLAY_WINDOW"));
        addButtonSound(quitButton, () -> System.exit(0));
        addButtonSound(optionsButton, () -> listener.switchScreen("OPTIONS_WINDOW"));
    }

    // Helper to style buttons and add hover effects
    private void setupButtonStyle(JButton btn, ImageIcon normal, ImageIcon hover) {
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.addActionListener(this);
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { btn.setIcon(hover); }
            @Override
            public void mouseExited(MouseEvent e) { btn.setIcon(normal); }
        });
    }

    private void addButtonSound(JButton button, Runnable action) {
        button.addActionListener(e -> {
            sound.buttonClick();
            action.run();
        });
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

    @Override
    public void actionPerformed(ActionEvent e) {
        // Actions handled by lambdas above, but keeping this if needed for extension
        if (e.getSource() == playButton) {
            listener.switchScreen("PLAY_WINDOW");
        } else if (e.getSource() == quitButton) {
            System.exit(0);
        } else if (e.getSource() == optionsButton) {
            listener.switchScreen("OPTIONS_WINDOW");
        }
    }

    public void playMusic(int i) {
        sound.playMusic(i);
        musicPlays = true;
    }

    public boolean isMusicPlaying() { return musicPlays; }
}
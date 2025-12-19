package ui.menus;

import backend.core.GameScreenListener;
import backend.managers.AssetLoader; // [IMPORT]
import backend.managers.SoundManager;
import ui.components.CustomSliderUI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class OptionsPage extends JPanel implements ActionListener {

    private GameScreenListener listener;
    private SoundManager sound;
    private JButton backButton, musicToggleButton;
    private JSlider volumeSlider;
    private Image backgroundImage;
    private boolean musicPlays;
    private ImageIcon musicOn, musicOff, onHover, offHover, volumeIcon;

    public OptionsPage(GameScreenListener listener, SoundManager sound) {
        this.listener = listener;
        this.sound = sound;
        this.musicPlays = sound.isMusicEnabled();

        // Setup Panel
        this.setLayout(null);
        this.setPreferredSize(new Dimension(960, 540));

        backgroundImage = AssetLoader.bgLaunch;

        // Title Label (Audio Header)
        // Keeping this manual as it wasn't in AssetLoader, or you can add it there later.
        ImageIcon audioIcon = new ImageIcon(getClass().getResource("/resources/Backgrounds/audioIcon.gif"));
        JLabel title = new JLabel(audioIcon, SwingConstants.CENTER);
        title.setBounds(0, 10, 960, 150);
        title.setOpaque(false);
        this.add(title);

        // --- VOLUME SLIDER ---
        volumeSlider = new JSlider(0, 100, (int) (sound.getVolume() * 100));
        volumeSlider.setBounds(300, 150, 400, 50);
        volumeSlider.setMajorTickSpacing(25);
        volumeSlider.setMinorTickSpacing(5);
        volumeSlider.setPaintTicks(true);
        volumeSlider.setPaintLabels(false);
        volumeSlider.setOpaque(false);
        volumeSlider.setUI(new CustomSliderUI(volumeSlider));
        volumeSlider.addChangeListener(e -> {
            float volume = volumeSlider.getValue() / 100.0f;
            sound.setVolume(volume);
        });
        this.add(volumeSlider);

        // --- VOLUME ICON ---
        volumeIcon = new ImageIcon(AssetLoader.iconVolume);
        JLabel volumeLabel = new JLabel(volumeIcon, SwingConstants.CENTER);
        volumeLabel.setBounds(200, 150, 100, 50);
        this.add(volumeLabel);

        // --- MUSIC TOGGLE BUTTON ---
        musicOn  = new ImageIcon(AssetLoader.iconSpeaker);
        musicOff = new ImageIcon(AssetLoader.iconMute);
        onHover  = new ImageIcon(AssetLoader.iconSpeakerHover);
        offHover = new ImageIcon(AssetLoader.iconMuteHover);

        musicToggleButton = new JButton(musicPlays ? musicOn : musicOff);
        musicToggleButton.setBounds(400, 250, 150, 150);
        musicToggleButton.setBorderPainted(false);
        musicToggleButton.setContentAreaFilled(false);
        musicToggleButton.setFocusPainted(false);
        musicToggleButton.setOpaque(false);

        musicToggleButton.addActionListener(e -> toggleMusic());
        musicToggleButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                musicToggleButton.setIcon(musicPlays ? onHover : offHover);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                musicToggleButton.setIcon(musicPlays ? musicOn : musicOff);
            }
        });
        this.add(musicToggleButton);

        // --- BACK BUTTON ---
        ImageIcon backNormal = new ImageIcon(AssetLoader.btnBack);
        ImageIcon backHover  = new ImageIcon(AssetLoader.btnBackHover);

        backButton = new JButton(backNormal);
        backButton.setBounds(50, 450, 150, 40);
        setupButtonStyle(backButton, backNormal, backHover);

        // Add sound to back button
        backButton.addActionListener(e -> sound.buttonClick());
        this.add(backButton);
    }

    // Helper to style buttons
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
        if (e.getSource() == backButton) {
            listener.switchScreen("LAUNCH");
        }
    }

    private void toggleMusic() {
        if (musicPlays) {
            sound.setMusicEnabled(false);
            musicPlays = false;
            musicToggleButton.setIcon(musicOff);
        } else {
            sound.setMusicEnabled(true);
            sound.playMusic(0);
            musicPlays = true;
            musicToggleButton.setIcon(musicOn);
        }
    }
}
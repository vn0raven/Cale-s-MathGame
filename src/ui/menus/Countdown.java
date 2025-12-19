package ui.menus;

import backend.core.GameScreenListener;
import backend.managers.AssetLoader; // [IMPORT]
import backend.managers.SoundManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Countdown extends JPanel {

    private GameScreenListener listener;
    private JLabel label;
    private int difficulty;
    private boolean isStory;
    private SoundManager sound;
    private int countdownStep = 0;
    private Image bgCountdown;

    public Countdown(int difficulty, boolean isStory, GameScreenListener listener, SoundManager sound) {
        this.sound = sound;
        this.difficulty = difficulty;
        this.isStory = isStory;
        this.listener = listener;

        bgCountdown = AssetLoader.bgPauseMenu;

        this.setLayout(null);
        this.setPreferredSize(new Dimension(960, 540));
        this.setOpaque(false);

        ImageIcon readyIcon = new ImageIcon(AssetLoader.gifReady);
        label = new JLabel(readyIcon, SwingConstants.CENTER);
        label.setBounds(30, 185, 900, 200);
        label.setOpaque(false);

        this.add(label);

        startTimer();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (bgCountdown != null) {
            g.drawImage(bgCountdown, 0, 0, getWidth(), getHeight(), this);
        }
    }

    private void startTimer() {
        Timer timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                countdownStep++;
                if (countdownStep == 1) {
                    label.setIcon(new ImageIcon(AssetLoader.gifCountdown3));
                    if (sound != null) {
                        sound.stopMusic();
                        sound.playSE(5);
                    }
                } else if (countdownStep == 2) {
                    label.setIcon(new ImageIcon(AssetLoader.gifCountdown2));
                    if (sound != null) sound.playSE(5);
                } else if (countdownStep == 3) {
                    label.setIcon(new ImageIcon(AssetLoader.gifCountdown1));
                    if (sound != null) sound.playSE(5);
                } else {
                    ((Timer)e.getSource()).stop();
                    // Proceed to game
                    listener.startGameLevel();
                }
            }
        });
        timer.start();
    }
}
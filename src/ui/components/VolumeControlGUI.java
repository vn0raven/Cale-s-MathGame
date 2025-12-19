package ui.components;

import backend.managers.SoundManager;
import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class VolumeControlGUI extends JFrame {
    private SoundManager soundManager;
    private JSlider volumeSlider;
    private JButton playButton, stopButton, playSEButton;

    public VolumeControlGUI(SoundManager soundManager) {
        this.soundManager = soundManager; // Use the passed SoundManager

        // Volume slider (0 to 100)
        volumeSlider = new JSlider(0, 100, (int) (soundManager.getVolume() * 100));
        volumeSlider.setPaintTicks(false);
        volumeSlider.setPaintLabels(false);
        volumeSlider.setOpaque(false);
        volumeSlider.setUI(new CustomSliderUI(volumeSlider));
        volumeSlider.setOrientation(JSlider.HORIZONTAL);

        // Add change listener to adjust volume
        volumeSlider.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                float volume = volumeSlider.getValue() / 100.0f;
                soundManager.setVolume(volume);
            }
        });

        // Panel for buttons
        JPanel buttonPanel = new JPanel();
        playButton = new JButton("Play Music (Track 0)");
        stopButton = new JButton("Stop Music");
        playSEButton = new JButton("Play Sound Effect");

        playButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // FIXED: Only play if music is enabled
                if (soundManager.isMusicEnabled()) {
                    soundManager.playMusic(0); // Play first track
                }
            }
        });

        stopButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                soundManager.stopMusic();
            }
        });

        playSEButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                soundManager.buttonClick(); // Play button click SE
            }
        });

        buttonPanel.add(playButton);
        buttonPanel.add(stopButton);
        buttonPanel.add(playSEButton);

        add(volumeSlider, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Center the window
        setLocationRelativeTo(null);
    }
}
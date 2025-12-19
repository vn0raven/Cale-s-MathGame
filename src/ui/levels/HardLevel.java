package ui.levels;

import backend.core.GameScreenListener;
import backend.managers.AssetLoader; // [IMPORT]

public class HardLevel extends GameLevelBase {

    public HardLevel(GameScreenListener listener) {
        super(3, listener);

        setScrollingBackground(
                AssetLoader.bgHard,
                AssetLoader.bgHard2
        );

        // --- PLAY LEVEL MUSIC ---
        if (sound != null && sound.isMusicEnabled() && !sound.isPlaying()) {
            sound.playMusic(2); // Hard Level Music
        }
    }
}
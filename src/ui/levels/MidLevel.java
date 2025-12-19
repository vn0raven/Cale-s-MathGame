package ui.levels;

import backend.core.GameScreenListener;
import backend.managers.AssetLoader; // [IMPORT]

public class MidLevel extends GameLevelBase {

    public MidLevel(GameScreenListener listener) {
        super(2, listener);

        // We pass bgMid (mid1.png) twice for the loop.
        setScrollingBackground(
                AssetLoader.bgMid,
                AssetLoader.bgMid2
        );

        // --- PLAY LEVEL MUSIC ---
        if (sound != null && sound.isMusicEnabled() && !sound.isPlaying()) {
            sound.playMusic(0); // Normal Level Music
        }
    }
}
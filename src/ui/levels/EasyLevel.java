package ui.levels;

import backend.core.GameScreenListener;
import backend.managers.AssetLoader; // [IMPORT]

public class EasyLevel extends GameLevelBase {

    public EasyLevel(GameScreenListener listener) {
        super(1, listener);

        // We pass bgEasy for both slots to create a scrolling loop
        setScrollingBackground(
                AssetLoader.bgEasy,
                AssetLoader.bgEasy2
        );
    }
}
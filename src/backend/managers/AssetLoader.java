package backend.managers;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class AssetLoader {

    // ============================================================
    //  1. ENTITIES (Player & Boss)
    // ============================================================
    public static Image[] playerIdle;
    public static Image playerHappy; // Attack
    public static Image playerSad;   // Hurt

    public static Image[] bossIdle;
    public static Image bossAttack;
    public static Image bossHurt;
    public static Image bossMini; // The floating head

    // ============================================================
    //  2. PROJECTILES (Math Questions)
    // ============================================================
    public static Image pencil;
    public static Image bottle;
    public static Image crayon;
    public static Image eraser;
    public static Image food1;
    public static Image food2;
    public static Image food3;

    // ============================================================
    //  3. BACKGROUNDS (Levels & Menus)
    // ============================================================
    public static Image bgLaunch;     // cicBack.png
    public static Image bgPlayWindow; // playWindow.jpg
    public static Image bgEasy;       // easybg.png
    public static Image bgEasy2;
    public static Image bgNormal;     // bgnormal1.gif
    public static Image bgNormal2;
    public static Image bgHard;       // hardbg.png
    public static Image bgHard2;
    public static Image bgMid;        // mid1.png
    public static Image bgMid2;

    public static Image bgPauseMenu;  // pause.png
    public static Image bgLoseScreen; // loseBg.gif
    public static Image bgStageClear; // stageClear.gif

    // ============================================================
    //  4. UI OVERLAYS (GIFs & Screens)
    // ============================================================
    public static Image gifTitle;      // [UPDATED] calesMath.gif
    public static Image gifPaused;     // paused.gif
    public static Image gifGameOver;   // over.gif
    public static Image gifWinner;     // wimmer.gif (Text: "STAGE CLEARED")
    public static Image gifSelectMode; // selectMode.gif
    public static Image gifAudio;      // audioIcon.gif

    public static Image gifReady;      // ready.gif
    public static Image gifCountdown1; // 1.gif
    public static Image gifCountdown2; // 2.gif
    public static Image gifCountdown3; // 3.gif

    public static Image iconChapter;   // wimmer.gif (reused for chapter complete)

    // ============================================================
    //  5. UI BUTTONS & ICONS
    // ============================================================
    // Menu Navigation
    public static Image btnPlay, btnPlayHover;
    public static Image btnExit, btnExitHover;
    public static Image btnOption, btnOptionHover;
    public static Image btnBack, btnBackHover;
    public static Image btnMenu, btnMenuHover;
    public static Image btnNext, btnNextHover;
    public static Image btnResume, btnResumeHover;
    public static Image btnRetry, btnRetryHover;

    // Level Selection
    public static Image btnEasy, btnEasyHover;
    public static Image btnMid, btnMidHover;
    public static Image btnHard, btnHardHover;
    public static Image btnStory, btnStoryHover;

    // Settings
    public static Image iconSpeaker, iconSpeakerHover;
    public static Image iconMute, iconMuteHover;
    public static Image iconVolume; // Volume.png

    // ============================================================
    //  LOADER LOGIC
    // ============================================================

    public static void loadAssets() {
        System.out.println(" [SYSTEM] Initializing AssetLoader...");

        // --- PLAYER ---
        playerIdle = new Image[4];
        playerIdle[0] = loadImage("char1.png");
        playerIdle[1] = loadImage("char2.png");
        playerIdle[2] = loadImage("char3.png");
        playerIdle[3] = loadImage("char4.png");
        playerHappy   = loadImage("charhappy.png");
        playerSad     = loadImage("charsad.png");

        // --- BOSS ---
        bossIdle = new Image[3];
        bossIdle[0] = loadImage("Idle1.png");
        bossIdle[1] = loadImage("Idle2.png");
        bossIdle[2] = loadImage("Idle3.png");
        bossAttack  = loadImage("attack.png");
        bossHurt    = loadImage("damaged.png");
        bossMini    = loadImage("miniboss.jpg");

        // --- PROJECTILES ---
        pencil = loadImage("pencil.png");
        bottle = loadImage("bottle.png");
        crayon = loadImage("crayon.png");
        eraser = loadImage("eraser.png");
        food1 = loadImage("Food1.png");
        food2 = loadImage("Food2.png");
        food3 = loadImage("Food3.png");

        // --- BACKGROUNDS ---
        bgLaunch     = loadImage("cicBack.png");
        bgPlayWindow = loadImage("playWindow.jpg");
        bgEasy       = loadImage("easybg.png");
        bgEasy2      = loadImage("easybg2.png");
        bgNormal     = loadImage("bgnormal1.gif");
        bgNormal2    = loadImage("bgnormal2.gif");
        bgHard       = loadImage("hardbg.png");
        bgHard2      = loadImage("hardbg2.png");
        bgMid        = loadImage("mid1.png");
        bgMid2       = loadImage("mid2.png");

        bgPauseMenu  = loadImage("pause.png");
        bgLoseScreen = loadImage("loseBg.gif");
        bgStageClear = loadImage("gameWon.gif");

        // --- UI OVERLAYS ---
        gifTitle      = loadImage("calesMath.gif");

        gifPaused     = loadImage("paused.gif");
        gifGameOver   = loadImage("over.gif");
        gifWinner     = loadImage("wimmer.gif");
        gifSelectMode = loadImage("selectMode.gif");
        gifAudio      = loadImage("audioIcon.gif");
        iconChapter   = loadImage("wimmer.gif");

        gifReady      = loadImage("ready.gif");
        gifCountdown1 = loadImage("1.gif");
        gifCountdown2 = loadImage("2.gif");
        gifCountdown3 = loadImage("3.gif");

        // --- UI BUTTONS ---
        btnPlay        = loadImage("playButton.png");
        btnPlayHover   = loadImage("playButtonHover.png");
        btnExit        = loadImage("exitButton.png");
        btnExitHover   = loadImage("exitButtonHover.png");
        btnOption      = loadImage("optionButton.png");
        btnOptionHover = loadImage("optionButtonHover.png");

        btnBack        = loadImage("back.png");
        btnBackHover   = loadImage("backHover.png");
        btnMenu        = loadImage("menuButton.png");
        btnMenuHover   = loadImage("menuButtonHover.png");
        btnNext        = loadImage("nextButton.png");
        btnNextHover   = loadImage("nextButtonHover.png");

        btnResume      = loadImage("Resume.png");
        btnResumeHover = loadImage("ResumeHover.png");
        btnRetry       = loadImage("Retry.png");
        btnRetryHover  = loadImage("RetryHover.png");

        // --- LEVEL SELECT BUTTONS ---
        btnEasy       = loadImage("easy.png");
        btnEasyHover  = loadImage("easyHover.png");
        btnMid        = loadImage("mid.png");
        btnMidHover   = loadImage("midHover.png");
        btnHard       = loadImage("hard.png");
        btnHardHover  = loadImage("hardHover.png");
        btnStory      = loadImage("story.png");
        btnStoryHover = loadImage("storyHover.png");

        // --- ICONS ---
        iconSpeaker      = loadImage("speakerIcon.png");
        iconSpeakerHover = loadImage("speakerHover.png");
        iconMute         = loadImage("muteIcon.png");
        iconMuteHover    = loadImage("muteHover.png");
        iconVolume       = loadImage("Volume.png");

        System.out.println(" [SYSTEM] All Assets Loaded Successfully.");
    }

    private static Image loadImage(String filename) {
        String path = "/resources/Backgrounds/" + filename;
        try {
            URL url = AssetLoader.class.getResource(path);
            if (url != null) {
                return new ImageIcon(url).getImage();
            } else {
                System.err.println(" [ERROR] Asset not found: " + path);
                return null;
            }
        } catch (Exception e) {
            System.err.println(" [EXCEPTION] Failed to load: " + path);
            e.printStackTrace();
            return null;
        }
    }
}
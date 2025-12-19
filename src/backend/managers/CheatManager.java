package backend.managers;

import backend.core.GameController;
import backend.core.LevelController; // [NEW] Import Controller
import ui.components.GameHUD;
import javax.swing.*;
import java.awt.*;

public class CheatManager {

    public static boolean checkCheat(String input, GameHUD hud, JTextField inputField, LevelController controller) {

        // --- CHEAT: FORCE RECESS ---
        if (input.equalsIgnoreCase("recess")) {
            controller.cheatTriggerRecess();
            flashColor(inputField, Color.YELLOW);
            return true;
        }

        // --- CHEAT: SKIP CHAPTER ---
        if (input.equalsIgnoreCase("chapter")) {
            System.out.println(" [CHEAT] Skipping Chapter...");
            controller.cheatWinLevel();
            flashColor(inputField, Color.PINK);
            return true;
        }

        // --- CHEAT: FORCE GAME OVER ---
        if (input.equalsIgnoreCase("die")) { // New!
            controller.cheatLoseLevel();
            return true;
        }

        // --- CHEAT: INSTANT KILL BOSS ---
        if (input.equalsIgnoreCase("killboss")) {
            if (controller.questionManager.activeBoss != null) {
                System.out.println(" [CHEAT] Instantly Defeating Boss...");
                controller.questionManager.activeBoss.takeDamage(999999);
                flashColor(inputField, Color.MAGENTA);
                return true;
            }
        }

        // --- CHEAT: SKIP WAVE ---
        if (input.equalsIgnoreCase("wave")) {
            System.out.println(" [CHEAT] Skipping Wave...");
            controller.cheatSkipWave();
            flashColor(inputField, Color.BLUE);
            return true;
        }

        // --- CHEAT: SPAWN BOSSES ---
        if (input.equalsIgnoreCase("boss")) {
            System.out.println(" [CHEAT] Spawning Boss");
            controller.cheatSpawnBoss(false);
            flashColor(inputField, Color.RED);
            return true;
        }

        if (input.equalsIgnoreCase("mini")) {
            System.out.println(" [CHEAT] Spawning Mini-Boss");
            controller.cheatSpawnBoss(true);
            flashColor(inputField, Color.ORANGE);
            return true;
        }

        // --- CHEAT: GOD MODE ---
        if (input.equalsIgnoreCase("god")) {
            System.out.println(" [CHEAT] Initiating God Mode");
            GameController.godMode = !GameController.godMode;
            hud.updateStatus();
            flashColor(inputField, Color.CYAN);
            return true;
        }

        // --- CHEAT: HEAL ---
        if (input.equalsIgnoreCase("heal")) {
            GameController.heal(100);
            System.out.println(" [CHEAT] Initiating Heal");
            hud.updateStatus();
            flashColor(inputField, Color.GREEN);
            return true;
        }

        return false;
    }

    private static void flashColor(JTextField field, Color c) {
        field.setBackground(c);
        Timer t = new Timer(500, e -> {
            field.setBackground(Color.WHITE);
            field.setText("");
        });
        t.setRepeats(false);
        t.start();
    }
}
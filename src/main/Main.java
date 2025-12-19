package main;

import backend.managers.AssetLoader;
import backend.core.GameController;
import backend.data.SaveManager;
import backend.data.PlayerData;

import javax.swing.SwingUtilities;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        // 1. LOAD ASSETS
        System.out.println("-----------------------------------");
        AssetLoader.loadAssets();
        System.out.println(" [SYSTEM] Initializing Sound...");
        System.out.println(" [SYSTEM] Sound Loaded.");

        // 2. CONSOLE LOGIN
        Scanner scanner = new Scanner(System.in);

        System.out.println("-----------------------------------");
        System.out.println("    CALE'S MATH GAME - v2.0 SYSTEM ");
        System.out.println("-----------------------------------");
        System.out.print(" >> ENTER PLAYER ID: ");

        String nameInput = scanner.nextLine().trim();

        if (nameInput.isEmpty()) {
            nameInput = "Student"; // Changed default to fit school theme
            System.out.println(" >> No ID entered. Defaulting to 'Student'.");
        }

        nameInput = nameInput.replace(" ", "");

        // 3. LOAD DATA 
        PlayerData loadedData = SaveManager.loadGame(nameInput);

        if (loadedData != null) {
            GameController.player = loadedData;
            System.out.println(" >> WELCOME BACK, " + loadedData.playerName.toUpperCase());
            System.out.println(" >> CURRENT CHAPTER: " + loadedData.currentChapter);
        } else {
            GameController.player = new PlayerData(nameInput);
            SaveManager.saveGame(GameController.player);
            System.out.println(" >> NEW PROFILE CREATED: " + nameInput.toUpperCase());
        }

        // Initialize GameController state from loaded data
        // This ensures the buttons are locked/unlocked correctly at start
        GameController.storyChapter = GameController.player.currentChapter;
        GameController.easyCompleted = GameController.player.easyCompleted;
        GameController.midCompleted = GameController.player.midCompleted;

        System.out.println(" >> LAUNCHING GRAPHICAL INTERFACE...");
        System.out.println("-----------------------------------");

        // 4. SHUTDOWN HOOK
        // This runs when you click 'X' or stop the program
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n-----------------------------------");
            System.out.println(" [SYSTEM] SESSION TERMINATED.");

            if (GameController.player != null) {
                System.out.println(" [SYSTEM] Finalizing save for " + GameController.player.playerName + "...");
                GameController.syncAndSave();
            }

            System.out.println(" [SYSTEM] Goodbye.");
            System.out.println("-----------------------------------");
        }));

        // 5. LAUNCH WINDOW
        SwingUtilities.invokeLater(() -> {
            new MainFrame();
        });

        scanner.close();
    }
}
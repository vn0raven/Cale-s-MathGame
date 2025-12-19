package backend.data;

import java.io.*;

public class SaveManager {

    // DEFINE A FOLDER PATH
    private static final String SAVE_FOLDER = "saves/";

    public static void saveGame(PlayerData data) {
        // 1. Ensure the folder exists
        File folder = new File(SAVE_FOLDER);
        if (!folder.exists()) {
            folder.mkdir(); // Creates the "saves" directory if missing
        }

        String filename = SAVE_FOLDER + data.playerName + ".dat";

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(data);
            System.out.println(" [SYSTEM] Game Saved: " + filename);
        } catch (IOException e) {
            System.err.println(" [ERROR] Save Failed: " + e.getMessage());
        }
    }

    public static PlayerData loadGame(String name) {
        String filename = SAVE_FOLDER + name + ".dat";

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            return (PlayerData) ois.readObject();
        } catch (FileNotFoundException e) {
            return null; // File not found -> New Player
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
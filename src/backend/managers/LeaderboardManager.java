package backend.managers;

import backend.data.LeaderboardData;
import backend.data.LeaderboardEntry;
import java.io.*;
import java.util.List;

public class LeaderboardManager {

    private static final String FILE_PATH = "saves/leaderboard.dat";
    private static LeaderboardData data;

    // Load data once when game starts
    static {
        load();
    }

    public static LeaderboardData getData() {
        return data;
    }

    public static void submitScore(int difficulty, String name, int score) {
        if (data == null) load();

        // 1. Select the correct list based on difficulty
        List<LeaderboardEntry> targetList;
        if (difficulty == 1) {
            targetList = data.easyScores;
        } else if (difficulty == 2) {
            targetList = data.midScores;
        } else {
            targetList = data.hardScores;
        }

        // 2. Add the new score
        targetList.add(new LeaderboardEntry(name, score));

        // 3. Sort Descending (Highest score first)
        targetList.sort((a, b) -> b.score - a.score);

        while (targetList.size() > 3) {
            targetList.remove(targetList.size() - 1);
        }

        // 5. Save changes to file
        save();
    }

    private static void save() {
        try {
            File folder = new File("saves");
            if (!folder.exists()) folder.mkdir();

            ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_PATH));
            oos.writeObject(data);
            oos.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void load() {
        try {
            ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_PATH));
            data = (LeaderboardData) ois.readObject();
            ois.close();
        } catch (Exception e) {
            // If file doesn't exist or is corrupted, start fresh
            data = new LeaderboardData();
        }
    }
}
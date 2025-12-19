package backend.data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LeaderboardData implements Serializable {
    private static final long serialVersionUID = 1L;

    public List<LeaderboardEntry> easyScores = new ArrayList<>();
    public List<LeaderboardEntry> midScores = new ArrayList<>();
    public List<LeaderboardEntry> hardScores = new ArrayList<>();

    // Helper to add a score to the correct list
    public void addScore(int difficulty, String name, int score) {
        List<LeaderboardEntry> targetList;

        switch (difficulty) {
            case 1: targetList = easyScores; break;
            case 2: targetList = midScores; break;
            case 3: targetList = hardScores; break;
            default: return;
        }

        targetList.add(new LeaderboardEntry(name, score));
        Collections.sort(targetList);

        // Keep only Top 5
        if (targetList.size() > 5) {
            targetList.remove(targetList.size() - 1);
        }
    }
}
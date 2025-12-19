package backend.data;

import java.io.Serializable;

public class LeaderboardEntry implements Serializable, Comparable<LeaderboardEntry> {
    private static final long serialVersionUID = 1L;

    public String name;
    public int score;

    public LeaderboardEntry(String name, int score) {
        this.name = name;
        this.score = score;
    }

    @Override
    public int compareTo(LeaderboardEntry other) {
        return Integer.compare(other.score, this.score);
    }
}
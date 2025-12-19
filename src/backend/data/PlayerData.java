package backend.data;

import java.io.Serializable;

public class PlayerData implements Serializable {

    private static final long serialVersionUID = 1L;

    // --- IDENTITY ---
    public String playerName;

    // --- PROGRESS (Unlocks) ---
    public int currentChapter;        // Tracks Story Mode Progress (1, 2, 3...)
    public boolean easyCompleted;     // Unlocks Medium Mode
    public boolean midCompleted;      // Unlocks Hard Mode

    // --- SETTINGS ---
    public float volume;              // Persist volume across sessions

    public PlayerData(String name) {
        this.playerName = name;
        this.currentChapter = 1;      // Start at Chapter 1
        this.easyCompleted = false;
        this.midCompleted = false;
        this.volume = 1.0f;           // Default Max Volume
    }
}
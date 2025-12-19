package ui.components;

import backend.data.LeaderboardEntry;
import backend.data.LeaderboardData;
import backend.managers.LeaderboardManager;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Random;

public class LeaderboardPanel extends JPanel {

    // --- SCHOOL THEME COLORS ---
    private final Color COLOR_BOARD_BG = new Color(30, 50, 30, 240); // Dark Green
    private final Color COLOR_BORDER = new Color(101, 67, 33);       // Wood Brown
    private final Color COLOR_TRAY = new Color(85, 55, 25);          // Darker Wood for tray
    private final Color COLOR_SCREW = new Color(192, 192, 192);      // Silver

    // --- CHALK COLORS ---
    private final Color COLOR_TITLE = new Color(255, 223, 0);        // Gold Chalk
    private final Color COLOR_HEADER = new Color(135, 206, 250);     // Blue Chalk
    private final Color COLOR_TEXT = new Color(245, 245, 245);       // White Chalk

    // Pre-calculated noise for texture
    private final int[][] noiseMap;

    public LeaderboardPanel() {
        this.setOpaque(false);
        this.setPreferredSize(new Dimension(280, 420)); // Taller for the tray

        // Generate static noise map for texture
        noiseMap = new int[300][450];
        Random r = new Random();
        for(int i=0; i<300; i++) {
            for(int j=0; j<450; j++) {
                noiseMap[i][j] = r.nextInt(10); // Opacity 0-10
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight() - 20; // Reserve bottom 20px for tray

        // 1. Draw Board Background
        g2d.setColor(COLOR_BOARD_BG);
        g2d.fillRoundRect(5, 5, w - 10, h - 10, 15, 15);

        // 2. Apply Chalk Dust Texture (Noise)
        g2d.setColor(new Color(255, 255, 255, 15)); // Very faint white
        for(int i=5; i<w-10; i+=2) {
            for(int j=5; j<h-10; j+=2) {
                if (i < 300 && j < 450 && noiseMap[i][j] > 7) {
                    g2d.fillRect(i, j, 1, 1);
                }
            }
        }

        // 3. Draw Wood Frame
        g2d.setColor(COLOR_BORDER);
        g2d.setStroke(new BasicStroke(6f));
        g2d.drawRoundRect(5, 5, w - 10, h - 10, 15, 15);

        // 4. Draw Corner Screws (Silver)
        g2d.setColor(COLOR_SCREW);
        int r = 6; // Radius
        g2d.fillOval(10, 10, r*2, r*2);           // Top Left
        g2d.fillOval(w - 22, 10, r*2, r*2);       // Top Right
        g2d.fillOval(10, h - 22, r*2, r*2);       // Bottom Left
        g2d.fillOval(w - 22, h - 22, r*2, r*2);   // Bottom Right

        // Screw detail (line)
        g2d.setColor(Color.DARK_GRAY);
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawLine(10+r, 10+2, 10+r, 10+2*r-2);         // TL
        g2d.drawLine(w-22+r, 10+2, w-22+r, 10+2*r-2);     // TR
        g2d.drawLine(10+r, h-22+2, 10+r, h-22+2*r-2);     // BL
        g2d.drawLine(w-22+r, h-22+2, w-22+r, h-22+2*r-2); // BR

        // 5. Draw Chalk Tray (Ledge at bottom)
        g2d.setColor(COLOR_TRAY);
        g2d.fillRect(0, h - 5, w, 15);
        g2d.setColor(COLOR_BORDER); // Lip of tray
        g2d.fillRect(0, h + 10, w, 5);

        // --- CONTENT DRAWING ---
        LeaderboardData data = LeaderboardManager.getData();
        if (data == null) return;

        int x = 25;
        int y = 75;

        // TITLE
        g2d.setColor(COLOR_TITLE);
        g2d.setFont(new Font("Arial", Font.BOLD, 22));
        String title = "HONOR ROLL";
        int titleW = g2d.getFontMetrics().stringWidth(title);
        g2d.drawString(title, (w - titleW) / 2, 40);

        // Underline
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawLine(30, 48, w - 30, 48);

        // SECTIONS
        g2d.setFont(new Font("Monospaced", Font.BOLD, 14));

        y = drawSection(g2d, "EASY", data.easyScores, x, y);
        y = drawSection(g2d, "MEDIUM", data.midScores, x, y);
        drawSection(g2d, "HARD", data.hardScores, x, y);
    }

    private int drawSection(Graphics2D g, String difficulty, List<LeaderboardEntry> scores, int x, int y) {
        // Section Header
        g.setColor(COLOR_HEADER);
        g.drawString("★ " + difficulty + " ★", x, y);
        y += 20;

        g.setColor(COLOR_TEXT);
        if (scores.isEmpty()) {
            g.setFont(new Font("Arial", Font.ITALIC, 12));
            g.drawString("No records yet...", x + 10, y);
            y += 25;
            g.setFont(new Font("Monospaced", Font.BOLD, 14));
        } else {
            // Top 3 Limit
            int limit = Math.min(scores.size(), 3);

            for (int i = 0; i < limit; i++) {
                LeaderboardEntry e = scores.get(i);

                // Truncate name
                String safeName = e.name.length() > 8 ? e.name.substring(0, 8) : e.name;

                // Format line
                String line = String.format("%-3s %-9s %4d", (i + 1) + ".", safeName, e.score);

                g.drawString(line, x, y);
                y += 18;
            }
            y += 10;
        }
        return y;
    }
}
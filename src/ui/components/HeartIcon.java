package ui.components;

import javax.swing.*;
import java.awt.*;

public class HeartIcon extends JComponent {

    private Color color = Color.GRAY;

    public HeartIcon(int size, Color color) {
        this.color = color;
        setPreferredSize(new Dimension(size, size));
        setOpaque(false);
    }

    @Override
    public void setForeground(Color c) {
        this.color = c;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);

        int w = getWidth();
        int h = getHeight();

        Polygon heart = new Polygon();
        heart.addPoint(w / 2, h);
        heart.addPoint(0, h / 3);
        heart.addPoint(w / 4, 0);
        heart.addPoint(w / 2, h / 4);
        heart.addPoint(3 * w / 4, 0);
        heart.addPoint(w, h / 3);

        g2.fillPolygon(heart);
    }
}

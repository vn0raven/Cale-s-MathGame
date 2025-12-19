package ui.components;

import javax.swing.*;
import javax.swing.plaf.basic.BasicSliderUI;
import java.awt.*;

public class CustomSliderUI extends BasicSliderUI {

    private static final Color TRACK_BG = new Color(179, 32, 32);   // dark track
    private static final Color TRACK_FILL = new Color(255, 186, 36); // filled volume
    private static final Color THUMB_COLOR = new Color(0, 0, 0, 240);

    public CustomSliderUI(JSlider slider) {
        super(slider);
    }

    @Override
    public void paintTrack(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int trackHeight = 6;
        int cy = trackRect.y + (trackRect.height - trackHeight) / 2;

        // background track
        g2.setColor(TRACK_BG);
        g2.fillRoundRect(
                trackRect.x,
                cy,
                trackRect.width,
                trackHeight,
                trackHeight,
                trackHeight
        );

        // filled track (volume level)
        int fillWidth = thumbRect.x - trackRect.x + thumbRect.width / 2;
        g2.setColor(TRACK_FILL);
        g2.fillRoundRect(
                trackRect.x,
                cy,
                fillWidth,
                trackHeight,
                trackHeight,
                trackHeight
        );

        g2.dispose();
    }

    @Override
    public void paintThumb(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int size = 14;
        int x = thumbRect.x + (thumbRect.width - size) / 2;
        int y = thumbRect.y + (thumbRect.height - size) / 2;

        g2.setColor(THUMB_COLOR);
        g2.fillOval(x, y, size, size);

        g2.dispose();
    }

    @Override
    protected Dimension getThumbSize() {
        return new Dimension(14, 14);
    }
}

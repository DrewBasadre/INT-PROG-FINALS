package likha.ui;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class RoundedPanel extends JPanel {
    private final int radius;
    private final Color fill;
    private final Color stroke;

    public RoundedPanel() {
        this(18, Theme.CARD, Theme.LINE);
    }

    public RoundedPanel(int radius, Color fill, Color stroke) {
        this.radius = radius;
        this.fill = fill;
        this.stroke = stroke;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int width = getWidth() - 1;
        int height = getHeight() - 1;
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, width, height, radius, radius);
        g2.setColor(stroke);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(0, 0, width, height, radius, radius);
        g2.dispose();
        super.paintComponent(graphics);
    }
}

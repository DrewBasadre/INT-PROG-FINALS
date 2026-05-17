package likha.ui;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class ProgressRing extends JComponent {
    private int percent;
    private Color color = Theme.BLUE;

    public ProgressRing(int percent) {
        this.percent = clamp(percent);
        setPreferredSize(new Dimension(118, 118));
    }

    public void setPercent(int percent) {
        this.percent = clamp(percent);
        repaint();
    }

    public void setColor(Color color) {
        this.color = color;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int size = Math.min(getWidth(), getHeight()) - 18;
        int x = (getWidth() - size) / 2;
        int y = (getHeight() - size) / 2;

        g2.setStroke(new BasicStroke(14, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(Theme.PRIMARY_LIGHT);
        g2.drawArc(x, y, size, size, 0, 360);
        g2.setColor(color);
        g2.drawArc(x, y, size, size, 90, -Math.round(360 * (percent / 100f)));

        String label = percent + "%";
        g2.setFont(Theme.SUBTITLE);
        FontMetrics metrics = g2.getFontMetrics();
        int labelX = (getWidth() - metrics.stringWidth(label)) / 2;
        int labelY = (getHeight() + metrics.getAscent()) / 2 - 4;
        g2.setColor(Theme.TEXT);
        g2.drawString(label, labelX, labelY);
        g2.dispose();
    }

    private int clamp(int value) {
        return Math.max(0, Math.min(100, value));
    }
}

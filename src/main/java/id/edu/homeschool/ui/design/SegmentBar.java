package id.edu.homeschool.ui.design;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;

/**
 * A stacked bar that shows how a total splits into up to three segments, such as completed,
 * outstanding and overdue tasks. Each segment has a soft gradient and a faint glow, and a light
 * separator marks where one segment ends and the next begins.
 */
public final class SegmentBar extends JComponent {

    private int[] values = new int[0];
    private Color[][] palettes = new Color[0][];

    public SegmentBar() {
        setOpaque(false);
        setPreferredSize(new Dimension(240, 16));
        setMinimumSize(new Dimension(60, 16));
    }

    /** Sets the segment sizes and their colours; {@code top} and {@code bottom} shade one segment. */
    public void setSegments(int[] values, Color[] tops, Color[] bottoms) {
        this.values = values.clone();
        this.palettes = new Color[values.length][];
        for (int i = 0; i < values.length; i++) {
            palettes[i] = new Color[]{tops[i], bottoms[i]};
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int width = getWidth();
        int height = getHeight();
        int arc = Math.max(1, height);
        g.setColor(Theme.ACCENT_SOFT);
        g.fill(new RoundRectangle2D.Double(0, 0, width, height, arc, arc));

        int total = 0;
        for (int value : values) total += Math.max(0, value);
        if (total > 0) {
            double x = 0;
            for (int i = 0; i < values.length; i++) {
                int value = Math.max(0, values[i]);
                if (value == 0) continue;
                double segment = width * value / (double) total;
                Color[] palette = palettes[i];
                // Soft halo under the segment, then the gradient fill.
                g.setColor(withAlpha(palette[0], 60));
                g.fill(new RoundRectangle2D.Double(x - 1, -1, segment + 2, height + 2, arc, arc));
                g.setPaint(new GradientPaint(0, 0, palette[0], 0, height, palette[1]));
                g.fill(new RoundRectangle2D.Double(x, 0, segment, height, arc, arc));
                x += segment;
                if (i < values.length - 1 && x < width) {
                    g.setColor(withAlpha(Color.WHITE, 110));
                    g.fillRect((int) Math.round(x) - 1, 2, 2, height - 4);
                }
            }
        }
        g.dispose();
    }

    private static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }
}

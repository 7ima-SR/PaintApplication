package tools;

import gui.DrawingPanel;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Path2D;
import java.util.ArrayList;

/** Freehand drawing. */
public class BrushTool implements DrawingTool {

    /** One freehand stroke: its points, color and thickness. */
    public static class BrushStroke {

        private final ArrayList<Point> points = new ArrayList<>();
        private final Color color;
        private final int thickness;

        private BrushStroke(Color color, int thickness) {
            this.color = color;
            this.thickness = thickness;
        }

        public void draw(Graphics2D g2d) {
            g2d.setColor(color);

            // A single click leaves a round dot.
            if (points.size() == 1) {
                Point p = points.get(0);
                g2d.fillOval(p.x - thickness / 2, p.y - thickness / 2, thickness, thickness);
                return;
            }

            // Otherwise connect all points into one smooth path.
            g2d.setStroke(new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D path = new Path2D.Double();
            path.moveTo(points.get(0).x, points.get(0).y);
            for (int i = 1; i < points.size(); i++) {
                path.lineTo(points.get(i).x, points.get(i).y);
            }
            g2d.draw(path);
        }

        public Color getColor() {
            return color;
        }

        public int getThickness() {
            return thickness;
        }

        public int getPointCount() {
            return points.size();
        }
    }

    private final DrawingPanel panel;
    private Color color = Color.BLACK;
    private int thickness = 5;
    private BrushStroke currentStroke; // null while the mouse button is up

    public BrushTool(DrawingPanel panel) {
        this.panel = panel;
    }

    @Override
    public void mousePressed(Point point) {
        currentStroke = new BrushStroke(color, thickness);
        currentStroke.points.add(point);
        panel.addStroke(currentStroke);
    }

    @Override
    public void mouseDragged(Point point) {
        if (currentStroke != null) {
            currentStroke.points.add(point);
            panel.repaint();
        }
    }

    @Override
    public void mouseReleased(Point point) {
        currentStroke = null;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public void setThickness(int thickness) {
        this.thickness = thickness;
    }

    public int getThickness() {
        return thickness;
    }
}

package shapes;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;

/** An isosceles triangle: apex at the top center, base along the bottom. */
public class TriangleShape extends Shape {

    public TriangleShape(int x, int y, int width, int height, Color color) {
        super(x, y, width, height, color);
    }

    /** Builds the three corners from the current bounding box. */
    private Polygon toPolygon() {
        int[] xPoints = {x + width / 2, x, x + width};
        int[] yPoints = {y, y + height, y + height};
        return new Polygon(xPoints, yPoints, 3);
    }

    @Override
    public void draw(Graphics2D g2d) {
        applyStyle(g2d);
        g2d.drawPolygon(toPolygon());
    }

    @Override
    public boolean contains(int px, int py) {
        return hitsArea(toPolygon(), px, py);
    }
}

package shapes;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;

/** An oval inside the bounding box (a circle when width equals height). */
public class CircleShape extends Shape {

    public CircleShape(int x, int y, int width, int height, Color color) {
        super(x, y, width, height, color);
    }

    @Override
    public void draw(Graphics2D g2d) {
        applyStyle(g2d);
        g2d.drawOval(x, y, width, height);
    }

    @Override
    public boolean contains(int px, int py) {
        // The corners of the bounding box are outside the oval, so they do not count.
        return hitsArea(new Ellipse2D.Double(x, y, width, height), px, py);
    }
}

package shapes;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/** A rectangle that fills its bounding box. */
public class RectangleShape extends Shape {

    public RectangleShape(int x, int y, int width, int height, Color color) {
        super(x, y, width, height, color);
    }

    @Override
    public void draw(Graphics2D g2d) {
        applyStyle(g2d);
        g2d.drawRect(x, y, width, height);
    }

    @Override
    public boolean contains(int px, int py) {
        return hitsArea(new Rectangle(x, y, width, height), px, py);
    }
}

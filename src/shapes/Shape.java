package shapes;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * Abstract parent of all geometric shapes.
 * Every shape is described by its bounding box (x, y, width, height) and a color.
 */
public abstract class Shape {

    /** Smallest width/height a shape may have. */
    public static final int MIN_SIZE = 10;

    /** Thickness of the shape outline. */
    private static final float OUTLINE_WIDTH = 3f;

    /** How close (in pixels) a click must be to an outline to count as a hit. */
    protected static final int HIT_TOLERANCE = 5;

    protected int x;
    protected int y;
    protected int width;
    protected int height;
    private Color color;

    protected Shape(int x, int y, int width, int height, Color color) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.color = color;
    }

    /** Draws the shape. Each subclass draws its own geometry. */
    public abstract void draw(Graphics2D g2d);

    /** Returns true if the point (px, py) hits this shape. */
    public abstract boolean contains(int px, int py);

    /** Sets the color and outline style before a subclass draws. */
    protected void applyStyle(Graphics2D g2d) {
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(OUTLINE_WIDTH, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    }

    /** Hit test for closed shapes: inside the area, or very close to the outline. */
    protected boolean hitsArea(java.awt.Shape area, int px, int py) {
        return area.contains(px, py)
                || area.intersects(px - HIT_TOLERANCE, py - HIT_TOLERANCE,
                        2 * HIT_TOLERANCE, 2 * HIT_TOLERANCE);
    }

    /** Moves the shape without changing its size or color. */
    public void move(int dx, int dy) {
        x += dx;
        y += dy;
    }

    /** Gives the shape a new bounding box. Width and height never drop below the minimum. */
    public void resize(int newX, int newY, int newWidth, int newHeight) {
        x = newX;
        y = newY;
        width = Math.max(newWidth, getMinimumWidth());
        height = Math.max(newHeight, getMinimumHeight());
    }

    public int getMinimumWidth() {
        return MIN_SIZE;
    }

    public int getMinimumHeight() {
        return MIN_SIZE;
    }

    /** Used to reject shapes created by an accidental click or a tiny drag. */
    public boolean isLargeEnough() {
        return width >= MIN_SIZE && height >= MIN_SIZE;
    }

    /** Returns a copy of the bounding box, so callers cannot modify the shape through it. */
    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }
}

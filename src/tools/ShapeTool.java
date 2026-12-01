package tools;

import enums.ShapeType;
import gui.DrawingPanel;
import shapes.CircleShape;
import shapes.LineShape;
import shapes.RectangleShape;
import shapes.Shape;
import shapes.TriangleShape;

import java.awt.Graphics2D;
import java.awt.Point;

/** Creates one kind of shape by pressing, dragging and releasing the mouse. */
public class ShapeTool implements DrawingTool {

    private final DrawingPanel panel;
    private final ShapeType shapeType;
    private Point start;     // where the mouse was pressed
    private Shape preview;   // shape shown while dragging

    public ShapeTool(DrawingPanel panel, ShapeType shapeType) {
        this.panel = panel;
        this.shapeType = shapeType;
    }

    @Override
    public void mousePressed(Point point) {
        start = point;
        preview = null;
    }

    @Override
    public void mouseDragged(Point point) {
        if (start != null) {
            preview = createShape(start, point);
            panel.repaint();
        }
    }

    @Override
    public void mouseReleased(Point point) {
        if (start == null) {
            return;
        }
        Shape shape = createShape(start, point);
        if (shape.isLargeEnough()) {
            panel.addShape(shape);
        }
        start = null;
        preview = null;
        panel.repaint();
    }

    @Override
    public void drawOverlay(Graphics2D g2d) {
        if (preview != null) {
            preview.draw(g2d);
        }
    }

    /** The only place where the program needs to know which class to create. */
    private Shape createShape(Point from, Point to) {
        // These values work for a drag in any direction.
        int x = Math.min(from.x, to.x);
        int y = Math.min(from.y, to.y);
        int width = Math.abs(to.x - from.x);
        int height = Math.abs(to.y - from.y);

        return switch (shapeType) {
            case RECTANGLE -> new RectangleShape(x, y, width, height, panel.getCurrentColor());
            case CIRCLE -> new CircleShape(x, y, width, height, panel.getCurrentColor());
            case TRIANGLE -> new TriangleShape(x, y, width, height, panel.getCurrentColor());
            // A line needs the real start and end points to keep its direction.
            case LINE -> new LineShape(from.x, from.y, to.x, to.y, panel.getCurrentColor());
        };
    }
}

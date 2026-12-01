package tools;

import gui.DrawingPanel;
import shapes.Shape;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;

/** Selects, moves and resizes shapes. */
public class SelectionTool implements DrawingTool {

    /**
     * The eight resize handles. column: 0 = left, 1 = center, 2 = right.
     * row: 0 = top, 1 = middle, 2 = bottom.
     */
    public enum Handle {
        TOP_LEFT(0, 0, Cursor.NW_RESIZE_CURSOR),
        TOP_CENTER(1, 0, Cursor.N_RESIZE_CURSOR),
        TOP_RIGHT(2, 0, Cursor.NE_RESIZE_CURSOR),
        MIDDLE_LEFT(0, 1, Cursor.W_RESIZE_CURSOR),
        MIDDLE_RIGHT(2, 1, Cursor.E_RESIZE_CURSOR),
        BOTTOM_LEFT(0, 2, Cursor.SW_RESIZE_CURSOR),
        BOTTOM_CENTER(1, 2, Cursor.S_RESIZE_CURSOR),
        BOTTOM_RIGHT(2, 2, Cursor.SE_RESIZE_CURSOR);

        private final int column;
        private final int row;
        private final int cursorType;

        Handle(int column, int row, int cursorType) {
            this.column = column;
            this.row = row;
            this.cursorType = cursorType;
        }

        /** Center of this handle on the given bounding box. */
        public Point positionOn(Rectangle bounds) {
            return new Point(bounds.x + bounds.width * column / 2,
                    bounds.y + bounds.height * row / 2);
        }
    }

    private static final int HANDLE_SIZE = 8;
    private static final Color SELECTION_COLOR = new Color(0, 120, 215);

    private final DrawingPanel panel;
    private Handle activeHandle;           // handle being dragged, or null
    private boolean moving;                // true while a shape is being moved
    private Point lastPoint;               // previous mouse position while moving
    private Point pressPoint;              // where a resize started
    private Rectangle boundsBeforeResize;  // shape bounds when the resize started

    public SelectionTool(DrawingPanel panel) {
        this.panel = panel;
    }

    @Override
    public void mousePressed(Point point) {
        // 1. A handle of the selected shape has priority: start resizing.
        activeHandle = findHandle(point);
        if (activeHandle != null) {
            pressPoint = point;
            boundsBeforeResize = panel.getSelectedShape().getBounds();
            return;
        }

        // 2. Otherwise select the shape under the mouse (null deselects) and allow moving.
        Shape shape = panel.findShapeAt(point);
        panel.setSelectedShape(shape);
        moving = shape != null;
        lastPoint = point;
    }

    @Override
    public void mouseDragged(Point point) {
        Shape shape = panel.getSelectedShape();
        if (shape == null) {
            return; // nothing to move, e.g. it was deleted during the drag
        }

        if (activeHandle != null) {
            resize(shape, point);
        } else if (moving) {
            shape.move(point.x - lastPoint.x, point.y - lastPoint.y);
            lastPoint = point;
        }
        panel.repaint();
    }

    @Override
    public void mouseReleased(Point point) {
        activeHandle = null;
        moving = false;
        mouseMoved(point); // refresh the cursor
    }

    @Override
    public void mouseMoved(Point point) {
        Handle handle = findHandle(point);
        if (handle != null) {
            panel.setCursor(Cursor.getPredefinedCursor(handle.cursorType));
        } else if (panel.findShapeAt(point) != null) {
            panel.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
        } else {
            panel.setCursor(getCursor());
        }
    }

    @Override
    public Cursor getCursor() {
        return Cursor.getDefaultCursor();
    }

    /**
     * Moves only the edges that belong to the dragged handle. The opposite edges
     * stay fixed, and an edge can never cross over them.
     */
    private void resize(Shape shape, Point point) {
        int dx = point.x - pressPoint.x;
        int dy = point.y - pressPoint.y;

        int left = boundsBeforeResize.x;
        int top = boundsBeforeResize.y;
        int right = left + boundsBeforeResize.width;
        int bottom = top + boundsBeforeResize.height;

        if (activeHandle.column == 0) {
            left = Math.min(left + dx, right - shape.getMinimumWidth());
        } else if (activeHandle.column == 2) {
            right = Math.max(right + dx, left + shape.getMinimumWidth());
        }

        if (activeHandle.row == 0) {
            top = Math.min(top + dy, bottom - shape.getMinimumHeight());
        } else if (activeHandle.row == 2) {
            bottom = Math.max(bottom + dy, top + shape.getMinimumHeight());
        }

        shape.resize(left, top, right - left, bottom - top);
    }

    /** Returns the handle of the selected shape under the point, or null. */
    private Handle findHandle(Point point) {
        Shape shape = panel.getSelectedShape();
        if (shape == null) {
            return null;
        }
        Rectangle bounds = shape.getBounds();
        for (Handle handle : Handle.values()) {
            Point center = handle.positionOn(bounds);
            // The clickable area is slightly larger than the drawn square.
            if (Math.abs(point.x - center.x) <= HANDLE_SIZE / 2 + 1
                    && Math.abs(point.y - center.y) <= HANDLE_SIZE / 2 + 1) {
                return handle;
            }
        }
        return null;
    }

    /** Draws the dashed selection border and the eight handles. */
    @Override
    public void drawOverlay(Graphics2D g2d) {
        Shape shape = panel.getSelectedShape();
        if (shape == null) {
            return;
        }
        Rectangle bounds = shape.getBounds();

        g2d.setColor(SELECTION_COLOR);
        g2d.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10f, new float[]{5f, 4f}, 0f));
        g2d.drawRect(bounds.x, bounds.y, bounds.width, bounds.height);

        g2d.setStroke(new BasicStroke(1f));
        for (Handle handle : Handle.values()) {
            Point center = handle.positionOn(bounds);
            int x = center.x - HANDLE_SIZE / 2;
            int y = center.y - HANDLE_SIZE / 2;
            g2d.setColor(Color.WHITE);
            g2d.fillRect(x, y, HANDLE_SIZE, HANDLE_SIZE);
            g2d.setColor(SELECTION_COLOR);
            g2d.drawRect(x, y, HANDLE_SIZE, HANDLE_SIZE);
        }
    }
}

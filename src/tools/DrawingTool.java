package tools;

import java.awt.Cursor;
import java.awt.Graphics2D;
import java.awt.Point;

/** Common behaviour of every tool. The DrawingPanel forwards mouse actions to the active tool. */
public interface DrawingTool {

    void mousePressed(Point point);

    void mouseDragged(Point point);

    void mouseReleased(Point point);

    /** Mouse moved with no button held. Most tools ignore this. */
    default void mouseMoved(Point point) {
    }

    /** Draws temporary graphics on top of the canvas (preview, selection border). */
    default void drawOverlay(Graphics2D g2d) {
    }

    /** Cursor shown when this tool becomes active. */
    default Cursor getCursor() {
        return Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR);
    }
}

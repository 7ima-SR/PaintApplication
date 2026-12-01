package shapes;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;

/**
 * A straight line. It is stored as a bounding box (like every shape) plus the
 * diagonal it follows, so width and height are never negative.
 */
public class LineShape extends Shape {

    /** True: bottom-left to top-right. False: top-left to bottom-right. */
    private final boolean slopesUp;

    public LineShape(int startX, int startY, int endX, int endY, Color color) {
        super(Math.min(startX, endX), Math.min(startY, endY),
                Math.abs(endX - startX), Math.abs(endY - startY), color);
        // The line goes up when x and y change in opposite directions.
        slopesUp = (long) (endX - startX) * (endY - startY) < 0;
    }

    private Line2D toLine() {
        int leftY = slopesUp ? y + height : y;
        int rightY = slopesUp ? y : y + height;
        return new Line2D.Double(x, leftY, x + width, rightY);
    }

    @Override
    public void draw(Graphics2D g2d) {
        applyStyle(g2d);
        g2d.draw(toLine());
    }

    @Override
    public boolean contains(int px, int py) {
        // A line has no area, so measure the distance from the point to the line.
        return toLine().ptSegDist(px, py) <= HIT_TOLERANCE;
    }

    /** A line may be perfectly vertical (width 0) if it is tall enough. */
    @Override
    public int getMinimumWidth() {
        return height >= MIN_SIZE ? 0 : MIN_SIZE;
    }

    /** A line may be perfectly horizontal (height 0) if it is wide enough. */
    @Override
    public int getMinimumHeight() {
        return width >= MIN_SIZE ? 0 : MIN_SIZE;
    }

    @Override
    public void resize(int newX, int newY, int newWidth, int newHeight) {
        x = newX;
        y = newY;
        width = Math.max(newWidth, 0);
        height = Math.max(newHeight, 0);
        // Do not let the line shrink to a dot.
        if (width < MIN_SIZE && height < MIN_SIZE) {
            width = MIN_SIZE;
        }
    }

    @Override
    public boolean isLargeEnough() {
        return width >= MIN_SIZE || height >= MIN_SIZE;
    }
}

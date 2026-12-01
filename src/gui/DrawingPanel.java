package gui;

import enums.ShapeType;
import shapes.Shape;
import tools.BrushTool;
import tools.DrawingTool;
import tools.SelectionTool;
import tools.ShapeTool;
import tools.ToolType;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.EnumMap;

/** The white canvas. Stores the drawing and passes mouse actions to the active tool. */
public class DrawingPanel extends JPanel {

    private final ArrayList<Shape> shapes = new ArrayList<>();
    private final ArrayList<BrushTool.BrushStroke> strokes = new ArrayList<>();
    private final EnumMap<ToolType, DrawingTool> tools = new EnumMap<>(ToolType.class);
    private final BrushTool brushTool = new BrushTool(this);
    private final StatusBar statusBar;

    private DrawingTool activeTool;
    private Shape selectedShape;  // null when nothing is selected
    private Color currentColor = Color.BLACK;

    public DrawingPanel(StatusBar statusBar) {
        this.statusBar = statusBar;
        setBackground(Color.WHITE);

        tools.put(ToolType.BRUSH, brushTool);
        tools.put(ToolType.SELECT, new SelectionTool(this));
        tools.put(ToolType.RECTANGLE, new ShapeTool(this, ShapeType.RECTANGLE));
        tools.put(ToolType.CIRCLE, new ShapeTool(this, ShapeType.CIRCLE));
        tools.put(ToolType.LINE, new ShapeTool(this, ShapeType.LINE));
        tools.put(ToolType.TRIANGLE, new ShapeTool(this, ShapeType.TRIANGLE));

        // MouseAdapter implements both MouseListener and MouseMotionListener.
        MouseHandler mouseHandler = new MouseHandler();
        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
    }

    // ---------- Tool and style settings ----------

    public void setTool(ToolType type) {
        activeTool = tools.get(type);
        if (type != ToolType.SELECT) {
            selectedShape = null;
        }
        setCursor(activeTool.getCursor());
        statusBar.setTool(type);
        repaint();
    }

    /** Sets the color for new drawings and recolors the selected shape, if there is one. */
    public void applyColor(Color color) {
        currentColor = color;
        brushTool.setColor(color);
        if (selectedShape != null) {
            selectedShape.setColor(color);
        }
        statusBar.setColor(color);
        repaint();
    }

    public Color getCurrentColor() {
        return currentColor;
    }

    public void setBrushThickness(int thickness) {
        brushTool.setThickness(thickness);
        statusBar.setBrushSize(thickness);
    }

    public int getBrushThickness() {
        return brushTool.getThickness();
    }

    // ---------- Drawing objects ----------

    public void addShape(Shape shape) {
        shapes.add(shape);
        repaint();
    }

    public void addStroke(BrushTool.BrushStroke stroke) {
        strokes.add(stroke);
        repaint();
    }

    /** Returns the topmost shape at the point, or null. */
    public Shape findShapeAt(Point point) {
        // Search backwards because the last shape added is drawn on top.
        for (int i = shapes.size() - 1; i >= 0; i--) {
            if (shapes.get(i).contains(point.x, point.y)) {
                return shapes.get(i);
            }
        }
        return null;
    }

    public Shape getSelectedShape() {
        return selectedShape;
    }

    public void setSelectedShape(Shape shape) {
        selectedShape = shape;
        repaint();
    }

    public void deleteSelectedShape() {
        if (selectedShape != null) {
            shapes.remove(selectedShape);
            selectedShape = null;
            repaint();
        }
    }

    public void clearCanvas() {
        shapes.clear();
        strokes.clear();
        selectedShape = null;
        repaint();
    }

    public boolean isEmpty() {
        return shapes.isEmpty() && strokes.isEmpty();
    }

    // ---------- Painting ----------

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // paints the white background
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (BrushTool.BrushStroke stroke : strokes) {
            stroke.draw(g2d);
        }
        // Polymorphism: each shape knows how to draw itself.
        for (Shape shape : shapes) {
            shape.draw(g2d);
        }
        if (activeTool != null) {
            activeTool.drawOverlay(g2d);
        }
        g2d.dispose();
    }

    // ---------- Mouse handling ----------

    private class MouseHandler extends MouseAdapter {

        private boolean leftButtonDown; // ignore drags that did not start with the left button

        @Override
        public void mousePressed(MouseEvent e) {
            if (SwingUtilities.isLeftMouseButton(e) && activeTool != null) {
                leftButtonDown = true;
                activeTool.mousePressed(e.getPoint());
            }
        }

        @Override
        public void mouseDragged(MouseEvent e) {
            Point point = keepInside(e.getPoint());
            statusBar.setMousePosition(point);
            if (leftButtonDown) {
                activeTool.mouseDragged(point);
            }
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            if (SwingUtilities.isLeftMouseButton(e) && leftButtonDown) {
                leftButtonDown = false;
                activeTool.mouseReleased(keepInside(e.getPoint()));
            }
        }

        @Override
        public void mouseMoved(MouseEvent e) {
            statusBar.setMousePosition(e.getPoint());
            if (activeTool != null) {
                activeTool.mouseMoved(e.getPoint());
            }
        }

        @Override
        public void mouseExited(MouseEvent e) {
            statusBar.setMousePosition(null);
        }

        /** Dragging outside the window must not push drawings off the canvas. */
        private Point keepInside(Point p) {
            int x = Math.max(0, Math.min(p.x, getWidth() - 1));
            int y = Math.max(0, Math.min(p.y, getHeight() - 1));
            return new Point(x, y);
        }
    }
}

# Code Guide

Every file, in the assignment's stage order: purpose, variables, methods, interactions and full code.
This order is for reading and presenting; the files depend on each other, so compile the whole project together.

## Stage 1: structure and basic GUI

### `src/Main.java`

**Purpose:** Application entry point.

**Important variables:** None.

**Methods:** `main` uses `SwingUtilities.invokeLater` so the window is built on the Event Dispatch Thread.

**Interactions:** Creates and shows `MainFrame`.

```java
import gui.MainFrame;

import javax.swing.SwingUtilities;

/** Entry point of the Java Paint application. */
public class Main {

    public static void main(String[] args) {
        // Swing components must be created on the Event Dispatch Thread.
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
```

### `src/gui/MainFrame.java`

**Purpose:** The main window and menu bar.

**Important variables:** `statusBar`, `drawingPanel`, `toolBar`: the three parts the window is composed of.

**Methods:** Constructor lays out the parts with `BorderLayout`. `useLightTheme` sets the look and feel. `createMenuBar` and `menuItem` build the menus. `newDrawing` confirms, clears and resets. `showAbout` shows a dialog.

**Interactions:** Creates `StatusBar`, passes it to `DrawingPanel`, passes the panel to `ToolBar`. Menu items call the panel.

```java
package gui;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

/** The main window. It is composed of a ToolBar, a DrawingPanel and a StatusBar. */
public class MainFrame extends JFrame {

    private final StatusBar statusBar;
    private final DrawingPanel drawingPanel;
    private final ToolBar toolBar;

    public MainFrame() {
        super("Java Paint");
        useLightTheme();

        statusBar = new StatusBar();
        drawingPanel = new DrawingPanel(statusBar);
        toolBar = new ToolBar(drawingPanel);

        setJMenuBar(createMenuBar());
        add(toolBar, BorderLayout.NORTH);
        add(drawingPanel, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setMinimumSize(new Dimension(950, 500));
        setLocationRelativeTo(null); // center on screen
    }

    /** Java's cross-platform look and feel, which is light on every system. */
    private static void useLightTheme() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Could not set look and feel: " + e.getMessage());
        }
    }

    private JMenuBar createMenuBar() {
        JMenu fileMenu = new JMenu("File");
        fileMenu.add(menuItem("New",
                KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK), this::newDrawing));
        fileMenu.add(menuItem("Exit",
                KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK), this::dispose));

        JMenu editMenu = new JMenu("Edit");
        editMenu.add(menuItem("Clear Canvas", null, () -> drawingPanel.clearCanvas()));
        editMenu.add(menuItem("Delete Selected Shape",
                KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), () -> drawingPanel.deleteSelectedShape()));

        JMenu helpMenu = new JMenu("Help");
        helpMenu.add(menuItem("About", null, this::showAbout));

        JMenuBar menuBar = new JMenuBar();
        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(helpMenu);
        return menuBar;
    }

    /** Helper that avoids repeating the same code for every menu item. */
    private JMenuItem menuItem(String text, KeyStroke shortcut, Runnable action) {
        JMenuItem item = new JMenuItem(text);
        item.setAccelerator(shortcut);
        item.addActionListener(e -> action.run());
        return item;
    }

    /** Starts over. Asks first, because the current drawing will be lost. */
    private void newDrawing() {
        if (!drawingPanel.isEmpty()) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "Discard the current drawing?", "New", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }
        drawingPanel.clearCanvas();
        toolBar.reset();
    }

    private void showAbout() {
        JOptionPane.showMessageDialog(this,
                "Java Paint\nA simple drawing application built with Java Swing.",
                "About", JOptionPane.INFORMATION_MESSAGE);
    }
}
```

### `src/gui/DrawingPanel.java`

**Purpose:** The canvas and the coordinator.

**Important variables:** `shapes`, `strokes`: what has been drawn. `tools`: one tool object per `ToolType`. `activeTool`, `selectedShape`, `currentColor`.

**Methods:** `setTool`, `applyColor`, `setBrushThickness` change settings. `addShape`, `addStroke`, `findShapeAt`, `deleteSelectedShape`, `clearCanvas` manage drawings. `paintComponent` redraws everything from the lists. `MouseHandler` (a `MouseAdapter`, which implements `MouseListener` and `MouseMotionListener`) forwards left-button actions to the active tool.

**Interactions:** Tools call it to add or find shapes. It updates the `StatusBar`.

```java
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
```

### `src/gui/StatusBar.java`

**Purpose:** Shows the current state at the bottom.

**Important variables:** Four labels: tool, color, size, mouse position.

**Methods:** `setTool`, `setColor`, `setBrushSize`, `setMousePosition`. The inner class `ColorIcon` draws the color square.

**Interactions:** Updated by `DrawingPanel`.

```java
package gui;

import tools.ToolType;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Point;

/** Bottom bar showing the tool, color, brush size and mouse position. */
public class StatusBar extends JPanel {

    private final JLabel toolLabel = new JLabel();
    private final JLabel colorLabel = new JLabel();
    private final JLabel sizeLabel = new JLabel();
    private final JLabel positionLabel = new JLabel();

    public StatusBar() {
        super(new FlowLayout(FlowLayout.LEFT, 20, 5));
        setBackground(new Color(245, 245, 245));
        setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(210, 210, 210)));
        add(toolLabel);
        add(colorLabel);
        add(sizeLabel);
        add(positionLabel);
        setMousePosition(null);
    }

    public void setTool(ToolType tool) {
        toolLabel.setText("Tool: " + tool.getLabel());
    }

    public void setColor(Color color) {
        colorLabel.setText(String.format("Color: #%02X%02X%02X",
                color.getRed(), color.getGreen(), color.getBlue()));
        colorLabel.setIcon(new ColorIcon(color));
    }

    public void setBrushSize(int size) {
        sizeLabel.setText("Brush size: " + size + " px");
    }

    /** Pass null when the mouse is not over the canvas. */
    public void setMousePosition(Point p) {
        positionLabel.setText(p == null ? "Mouse: -" : "Mouse: " + p.x + ", " + p.y);
    }

    /** A small colored square. */
    private static class ColorIcon implements Icon {

        private static final int SIZE = 12;
        private final Color color;

        ColorIcon(Color color) {
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            g.setColor(color);
            g.fillRect(x, y, SIZE, SIZE);
            g.setColor(Color.GRAY);
            g.drawRect(x, y, SIZE, SIZE);
        }

        @Override
        public int getIconWidth() {
            return SIZE + 1;
        }

        @Override
        public int getIconHeight() {
            return SIZE + 1;
        }
    }
}
```

## Stage 2: shape classes

### `src/shapes/Shape.java`

**Purpose:** Abstract parent of all shapes. Note: it has the same name as `java.awt.Shape`, so that one is written with its full name.

**Important variables:** `x`, `y`, `width`, `height` (bounding box), `color`, and the constants `MIN_SIZE` and `HIT_TOLERANCE`.

**Methods:** Abstract: `draw`, `contains`. Shared: `applyStyle`, `hitsArea`, `move`, `resize`, `getMinimumWidth/Height`, `isLargeEnough`, `getBounds`, `getColor`, `setColor`.

**Interactions:** Stored by `DrawingPanel`, changed by `SelectionTool`, created by `ShapeTool`.

```java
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
```

### `src/shapes/RectangleShape.java`

**Purpose:** A rectangle.

**Important variables:** Inherited only.

**Methods:** `draw` uses `drawRect`; `contains` tests the rectangle area.

**Interactions:** Extends `Shape`.

```java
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
```

### `src/shapes/CircleShape.java`

**Purpose:** An oval or circle.

**Important variables:** Inherited only.

**Methods:** `draw` uses `drawOval`; `contains` uses `Ellipse2D`, so empty corners do not count.

**Interactions:** Extends `Shape`.

```java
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
```

### `src/shapes/LineShape.java`

**Purpose:** A straight line.

**Important variables:** `slopesUp`: which diagonal of the bounding box the line follows.

**Methods:** `toLine` builds the line; `draw`; `contains` measures the distance to the line. Size methods are overridden so flat lines are allowed but a dot is not.

**Interactions:** Extends `Shape`.

```java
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
```

### `src/shapes/TriangleShape.java`

**Purpose:** An isosceles triangle.

**Important variables:** Inherited only.

**Methods:** `toPolygon` computes three corners; `draw`; `contains`.

**Interactions:** Extends `Shape`.

```java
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
```

## Stage 3: brush

### `src/tools/ToolType.java`

**Purpose:** The available tools.

**Important variables:** `label`: display text.

**Methods:** `getLabel`.

**Interactions:** Used by `ToolBar`, `DrawingPanel` and `StatusBar`.

```java
package tools;

/** The tools the user can choose in the toolbar. */
public enum ToolType {
    BRUSH("Brush"),
    SELECT("Select"),
    RECTANGLE("Rectangle"),
    CIRCLE("Circle"),
    LINE("Line"),
    TRIANGLE("Triangle");

    private final String label;

    ToolType(String label) {
        this.label = label;
    }

    /** Text shown on buttons and in the status bar. */
    public String getLabel() {
        return label;
    }
}
```

### `src/tools/DrawingTool.java`

**Purpose:** Interface that every tool implements.

**Important variables:** None.

**Methods:** `mousePressed`, `mouseDragged`, `mouseReleased`; default methods `mouseMoved`, `drawOverlay`, `getCursor`.

**Interactions:** Called by `DrawingPanel`.

```java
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
```

### `src/tools/BrushTool.java`

**Purpose:** Freehand drawing.

**Important variables:** `color`, `thickness`, `currentStroke`. The nested class `BrushStroke` stores `points`, `color`, `thickness`.

**Methods:** Press starts a stroke, drag adds points, release ends it. `BrushStroke.draw` paints a path, or a dot for a single click.

**Interactions:** Adds strokes to `DrawingPanel`.

```java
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
```

## Stage 4: adding shapes

### `src/enums/ShapeType.java`

**Purpose:** The supported shape kinds.

**Important variables:** Four constants.

**Methods:** None.

**Interactions:** Tells `ShapeTool` what to create.

```java
package enums;

/** The geometric shapes the application can create. */
public enum ShapeType {
    RECTANGLE,
    CIRCLE,
    LINE,
    TRIANGLE
}
```

### `src/tools/ShapeTool.java`

**Purpose:** Creates shapes by dragging. One object per shape type.

**Important variables:** `shapeType`, `start`, `preview`.

**Methods:** Press records the start, drag builds a preview, release stores the shape if large enough. `drawOverlay` paints the preview. `createShape` picks the class.

**Interactions:** Adds shapes to `DrawingPanel`.

```java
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
```

## Stages 5 to 7: select, move, resize

### `src/tools/SelectionTool.java`

**Purpose:** Selection, dragging and resizing.

**Important variables:** `activeHandle`, `moving`, `lastPoint`, `pressPoint`, `boundsBeforeResize`. The nested enum `Handle` lists the eight handles by column and row.

**Methods:** `mousePressed` checks handles first, then shapes. `mouseDragged` resizes or moves. `resize` moves only the edges belonging to the handle and clamps them. `findHandle`, `drawOverlay`, `mouseMoved` (cursor feedback).

**Interactions:** Reads and sets the selection in `DrawingPanel`; calls `move` and `resize` on any `Shape`.

```java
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
```

## Stages 8 and 9: recoloring and toolbar

### `src/gui/ToolBar.java`

**Purpose:** Toolbar controls.

**Important variables:** `drawingPanel`, `toolButtons`, `sizeSlider`.

**Methods:** `addToolButtons` (one toggle per tool, grouped), `style` and `highlight` (active tool), `chooseColor` (`JColorChooser`, then `applyColor` recolors the selected shape), `reset`.

**Interactions:** Calls `DrawingPanel`.

```java
package gui;

import tools.ToolType;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JLabel;
import javax.swing.JSlider;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;
import java.awt.Color;
import java.awt.Dimension;
import java.util.EnumMap;

/** Tool buttons, color picker, brush size slider and Clear Canvas button. */
public class ToolBar extends JToolBar {

    private static final Color BACKGROUND = new Color(245, 245, 245);
    private static final Color ACTIVE_BACKGROUND = new Color(204, 228, 247);
    private static final Color ACTIVE_BORDER = new Color(0, 120, 215);
    private static final int DEFAULT_SIZE = 5;

    private final DrawingPanel drawingPanel;
    private final EnumMap<ToolType, JToggleButton> toolButtons = new EnumMap<>(ToolType.class);
    private final JSlider sizeSlider = new JSlider(1, 30, DEFAULT_SIZE);

    public ToolBar(DrawingPanel drawingPanel) {
        this.drawingPanel = drawingPanel;
        setFloatable(false);
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        addToolButtons();
        addSeparator();

        JButton colorButton = new JButton("Color Picker");
        colorButton.addActionListener(e -> chooseColor());
        style(colorButton);
        add(colorButton);
        addSeparator();

        add(new JLabel("Brush size "));
        sizeSlider.setOpaque(false);
        sizeSlider.setFocusable(false);
        sizeSlider.setMaximumSize(new Dimension(140, 30));
        sizeSlider.setPreferredSize(new Dimension(140, 30));
        sizeSlider.addChangeListener(e -> drawingPanel.setBrushThickness(sizeSlider.getValue()));
        add(sizeSlider);
        addSeparator();

        JButton clearButton = new JButton("Clear Canvas");
        clearButton.addActionListener(e -> drawingPanel.clearCanvas());
        style(clearButton);
        add(clearButton);
        add(Box.createHorizontalGlue());

        reset();
    }

    /** One toggle button per tool. The ButtonGroup keeps only one pressed. */
    private void addToolButtons() {
        ButtonGroup group = new ButtonGroup();
        for (ToolType type : ToolType.values()) {
            JToggleButton button = new JToggleButton(type.getLabel());
            style(button);
            button.addActionListener(e -> drawingPanel.setTool(type));
            // Highlight the active tool.
            button.addItemListener(e -> highlight(button, button.isSelected()));
            group.add(button);
            toolButtons.put(type, button);
            add(button);
            add(Box.createHorizontalStrut(4));
        }
    }

    /** Flat button style that looks the same on every operating system. */
    private void style(AbstractButton button) {
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        highlight(button, false);
    }

    private void highlight(AbstractButton button, boolean active) {
        button.setBackground(active ? ACTIVE_BACKGROUND : Color.WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(active ? ACTIVE_BORDER : new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
    }

    private void chooseColor() {
        Color chosen = JColorChooser.showDialog(this, "Choose a Color",
                drawingPanel.getCurrentColor());
        if (chosen != null) { // null means the user pressed Cancel
            drawingPanel.applyColor(chosen);
        }
    }

    /** Restores the starting settings: Brush tool, black, default size. */
    public void reset() {
        toolButtons.get(ToolType.BRUSH).setSelected(true);
        drawingPanel.setTool(ToolType.BRUSH);
        drawingPanel.applyColor(Color.BLACK);
        sizeSlider.setValue(DEFAULT_SIZE);
        drawingPanel.setBrushThickness(DEFAULT_SIZE);
    }
}
```

## Stage 10: testing

See the testing guide in `README.md`.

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

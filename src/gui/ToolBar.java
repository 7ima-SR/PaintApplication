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

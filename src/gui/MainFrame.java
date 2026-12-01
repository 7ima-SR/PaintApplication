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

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

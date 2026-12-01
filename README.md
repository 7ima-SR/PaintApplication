# Java Paint

A simple Paint application written in Java Swing: freehand brush, rectangle, oval, line and
triangle, plus select, move, resize, recolor and delete.

## Requirements
JDK 17 or later. No external libraries.

## How to run
Open a terminal in the `PaintApplication` folder:

    javac -d out -sourcepath src src/Main.java
    java -cp out Main

In IntelliJ IDEA, Eclipse or NetBeans: open the folder, mark `src` as the source root and run `Main`.

## How to use
| Action | How |
|---|---|
| Draw freehand | Choose **Brush** and drag. The slider sets the thickness (1 to 30 px). |
| Add a shape | Choose Rectangle, Circle, Line or Triangle and drag. |
| Select | Choose **Select** and click a shape. Click empty space to deselect. |
| Move | Drag the shape. |
| Resize | Drag one of the eight handles. |
| Change color | **Color Picker**. It sets the color for new drawings and recolors the selected shape. |
| Delete | Select a shape, then press Delete (or Edit > Delete Selected Shape). |
| Start over | **Clear Canvas** (immediate), or File > New (asks first and resets the settings). |

Shortcuts: Ctrl+N (New), Ctrl+Q (Exit), Delete (delete selected shape).

## Project structure

    PaintApplication/
    ├── README.md
    ├── CODE_GUIDE.md          explanation and full code of every file
    └── src/
        ├── Main.java
        ├── enums/ShapeType.java
        ├── gui/     MainFrame, DrawingPanel, ToolBar, StatusBar
        ├── shapes/  Shape, RectangleShape, CircleShape, LineShape, TriangleShape
        └── tools/   ToolType, DrawingTool, BrushTool, ShapeTool, SelectionTool

`ShapeTool.java` is the one class added to the assignment's list. It keeps the shape-drawing mouse
logic in a tool class (as the assignment asks) instead of inside `DrawingPanel`.

## Class responsibilities
| Class | Responsibility |
|---|---|
| Main | Starts the GUI on the Swing thread |
| MainFrame | Main window and menu bar; holds the toolbar, canvas and status bar |
| DrawingPanel | Canvas; stores drawings and selection, repaints, forwards mouse actions to the active tool |
| ToolBar | Tool buttons, color picker, brush size, Clear Canvas |
| StatusBar | Shows tool, color, brush size and mouse position |
| Shape | Abstract parent: position, size, color, move, resize |
| RectangleShape, CircleShape, LineShape, TriangleShape | Own drawing and hit detection |
| ToolType, ShapeType | Lists of tools and shape kinds |
| DrawingTool | Interface shared by all tools |
| BrushTool | Freehand strokes |
| ShapeTool | Creates shapes by dragging |
| SelectionTool | Select, move, resize, selection border and handles |

## OOP concepts used
- **Abstraction:** `Shape` declares `draw()` and `contains()` without saying how they work.
  `DrawingTool` does the same for mouse actions.
- **Inheritance:** the four shape classes extend `Shape` and reuse `move`, `resize` and `setColor`.
  `LineShape` overrides the size rules because a line may be perfectly flat.
- **Polymorphism:** `DrawingPanel` keeps an `ArrayList<Shape>` and calls `shape.draw()` without
  checking the type. It also calls `activeTool.mousePressed()` without knowing which tool is active.
- **Encapsulation:** fields are private or protected. `getBounds()` returns a copy, so outside code
  cannot change a shape through it.
- **Composition:** `MainFrame` has a `ToolBar`, `DrawingPanel` and `StatusBar`; `DrawingPanel` has
  the tools and the drawings.

## Testing guide
| # | Do this | Expected result |
|---|---|---|
| 1 | Start the program | Centered window titled "Java Paint", Brush highlighted |
| 2 | Drag with Brush | Continuous line that stays |
| 3 | Move the slider, draw again | New stroke is thicker, old ones unchanged |
| 4 | Draw each of the four shapes | Preview while dragging, shape stays on release |
| 5 | Drag up and to the left | Shape is still created correctly |
| 6 | Click once with a shape tool | Nothing is created |
| 7 | Minimize and restore the window | Everything is still there |
| 8 | Select each shape | Dashed border and eight handles |
| 9 | Click empty space | Selection disappears |
| 10 | Drag a selected shape | It follows the mouse, same size and color |
| 11 | Drag each of the eight handles | Only the matching sides move |
| 12 | Drag a handle past the opposite side | Shape stops at the minimum size |
| 13 | Select a shape, pick a color | Only that shape changes |
| 14 | With nothing selected, pick a color and draw | New drawing uses that color |
| 15 | Select a shape, press Delete | It is removed |
| 16 | Clear Canvas | Empty canvas |

## Known limitations
- Shapes are outlines, and they are always painted above brush strokes, even older shapes.
- Brush strokes cannot be selected, moved or recolored (only geometric shapes can).
- On a perfectly horizontal or vertical line, handles on opposite sides sit on top of each other,
  so it can only be stretched in one direction across its thin side. Move it or lengthen it as usual.
- No undo, save or open (not part of the assignment).

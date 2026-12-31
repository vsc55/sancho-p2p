package sancho.view.utility.dialogs;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.LineAttributes;
import org.eclipse.swt.graphics.Path;
import org.eclipse.swt.graphics.Transform;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;

/**
 * The line icons of the windows. They are drawn, not pictures, so they are sharp with any size, color and display
 * scaling. The coordinates are in a square of 24: M moves, L draws a line, C a curve, O a circle (center and radius) and
 * Z closes the shape.
 */
public enum DialogIcon {
   USERS("O 9 8.5 3.5 M 2.5 20 C 2.5 16 5.3 13.7 9 13.7 C 12.7 13.7 15.5 16 15.5 20 M 15.5 5.2 C 17 5.6 18.1 6.9 18.1 8.5 C 18.1 10.1 17 11.4 15.5 11.8 M 18 14.3 C 20.2 15.2 21.5 17.2 21.5 20"),
   ADD_USER("O 9.5 8.5 3.5 M 3 20 C 3 16 5.8 13.7 9.5 13.7 C 13.2 13.7 16 16 16 20 M 18.5 7 L 18.5 13 M 15.5 10 L 21.5 10"),
   OWNER("O 8 8 3.5 M 2 20 C 2 16 4.5 14 8 14 C 9.5 14 10.8 14.4 11.8 15.1 M 14 17 L 21.5 17 M 18.5 14 L 21.5 17 L 18.5 20"),
   KEY("O 8 15 4 M 11 12 L 19 4 M 16 7 L 19 10 M 13.5 9.5 L 15.5 11.5"),
   DELETE("M 4 7 L 20 7 M 9 7 L 9 4.5 L 15 4.5 L 15 7 M 6 7 L 7 20 L 17 20 L 18 7 M 10 11 L 10 16.5 M 14 11 L 14 16.5"),
   LOCK("M 5 11 L 19 11 L 19 20 L 5 20 Z M 8 11 L 8 8 C 8 5.8 9.8 4 12 4 C 14.2 4 16 5.8 16 8 L 16 11"),
   INFO("O 12 12 9 M 12 11 L 12 16.5 M 12 7.5 L 12 7.6"),
   WARNING("M 12 3.5 L 21.5 20 L 2.5 20 Z M 12 10 L 12 14.5 M 12 17.2 L 12 17.3");

   private static final float GRID = 24;
   private final String shape;

   DialogIcon(String shape) {
      this.shape = shape;
   }

   public Canvas createCanvas(Composite parent, int size, Color color) {
      Canvas canvas = new Canvas(parent, SWT.NO_FOCUS | SWT.DOUBLE_BUFFERED);
      GridData gridData = new GridData(SWT.BEGINNING, SWT.BEGINNING, false, false);
      gridData.widthHint = size;
      gridData.heightHint = size;
      canvas.setLayoutData(gridData);
      canvas.addPaintListener(event -> this.draw(event.gc, 0, 0, size, color, 2));
      return canvas;
   }

   // The width of the lines is also in the square of 24.
   void draw(GC gc, int x, int y, int size, Color color, float lineWidth) {
      Transform original = new Transform(gc.getDevice());
      Transform scaled = new Transform(gc.getDevice());
      Path path = new Path(gc.getDevice());

      try {
         gc.getTransform(original);
         gc.getTransform(scaled);
         scaled.translate(x, y);
         scaled.scale(size / GRID, size / GRID);
         gc.setTransform(scaled);
         gc.setAntialias(SWT.ON);
         gc.setForeground(color);
         gc.setLineAttributes(new LineAttributes(lineWidth, SWT.CAP_ROUND, SWT.JOIN_ROUND));
         this.addShape(path);
         gc.drawPath(path);
         gc.setTransform(original);
      } finally {
         path.dispose();
         scaled.dispose();
         original.dispose();
      }
   }

   private void addShape(Path path) {
      String[] parts = this.shape.split(" ");
      int i = 0;

      while (i < parts.length) {
         String command = parts[i++];
         float[] values = new float[parts.length];
         int count = 0;

         while (i < parts.length && !Character.isLetter(parts[i].charAt(0))) {
            values[count++] = Float.parseFloat(parts[i++]);
         }

         switch (command) {
            case "M":
               path.moveTo(values[0], values[1]);
               break;
            case "L":
               path.lineTo(values[0], values[1]);
               break;
            case "C":
               path.cubicTo(values[0], values[1], values[2], values[3], values[4], values[5]);
               break;
            case "O":
               float radius = values[2];
               path.moveTo(values[0] + radius, values[1]);
               path.addArc(values[0] - radius, values[1] - radius, 2 * radius, 2 * radius, 0, 360);
               break;
            default:
               path.close();
         }
      }
   }
}

package sancho.view.utility.dialogs;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.jface.preference.PreferenceConverter;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CLabel;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Scale;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Spinner;
import sancho.utility.VersionInfo;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;

/**
 * Base of the windows with the common look: a header with an icon, a title and a line that explains the window, then the
 * content and, below a line, the buttons. The button that accepts says what it does. In a window that deletes something,
 * Enter cancels. A small window can do without the header.
 */
public abstract class HeaderDialog extends Dialog {
   public enum Tone {
      NORMAL(31, 122, 61),
      INFORMATION(0, 99, 177),
      WARNING(138, 90, 0),
      DANGER(179, 38, 30);

      private final RGB rgb;

      Tone(int red, int green, int blue) {
         this.rgb = new RGB(red, green, blue);
      }

      // For texts and lines. The background can be dark, and then it has to be lighter.
      public Color getColor(Color background) {
         Color color = new Color(this.rgb);
         boolean dark = background.getRed() + background.getGreen() + background.getBlue() < 3 * 128;
         return dark ? mix(color, new Color(255, 255, 255), 45) : color;
      }
   }

   protected static final int MARGIN = 16;
   private static final int ICON_SIZE = 46;
   private static final int MAX_HEADER_CHARS = 60;
   private final String title;
   private Tone tone = Tone.NORMAL;
   private DialogIcon icon;
   private String heading = "";
   private String subheading = "";
   private Canvas iconCanvas;
   private CLabel headingLabel;
   private CLabel subheadingLabel;
   private String boundsPreference;

   protected HeaderDialog(Shell shell, String title) {
      super(shell);
      this.title = title;
   }

   // Without an icon, the header shows the first letter of the heading, which is then a name.
   protected void setHeader(DialogIcon icon, String heading, String subheading) {
      this.icon = icon;
      this.heading = heading;
      this.setSubheading(subheading);
   }

   // The same with the window open.
   protected void changeHeader(DialogIcon icon, String heading, String subheading) {
      this.icon = icon;
      this.setHeading(heading);
      this.setSubheading(subheading);
      this.iconCanvas.redraw();
   }

   // This one and the next one, also with the window open.
   protected void setHeading(String heading) {
      this.heading = heading;
      updateHeaderText(this.headingLabel, heading);
   }

   protected void setSubheading(String subheading) {
      this.subheading = subheading;
      updateHeaderText(this.subheadingLabel, subheading);
   }

   private static void updateHeaderText(CLabel label, String text) {
      if (label != null && !label.isDisposed() && !label.getText().equals(escape(text))) {
         label.setText(escape(text));
      }
   }

   protected Tone getTone() {
      return this.tone;
   }

   protected void setTone(Tone tone) {
      this.tone = tone;
   }

   // The window opens where it was the last time, and with the same size.
   protected void rememberBounds(String preference) {
      this.boundsPreference = preference;
   }

   protected void initializeBounds() {
      super.initializeBounds();
      if (this.boundsPreference != null) {
         Shell shell = this.getShell();
         Point minimum = shell.getSize();
         shell.setMinimumSize(minimum);
         Rectangle bounds = PreferenceLoader.loadRectangle(this.boundsPreference);
         if (bounds != null) {
            bounds.width = Math.max(bounds.width, minimum.x);
            bounds.height = Math.max(bounds.height, minimum.y);
            shell.setBounds(this.getConstrainedShellBounds(bounds));
         }
      }
   }

   // After showing or hiding a part of the content.
   protected void fitHeight() {
      Shell shell = this.getShell();
      if (shell.isVisible()) {
         Point size = shell.getSize();
         Point location = shell.getLocation();
         int height = shell.computeSize(shell.getClientArea().width, SWT.DEFAULT).y;
         shell.setBounds(this.getConstrainedShellBounds(new Rectangle(location.x, location.y, size.x, height)));
         shell.layout(true, true);
      }
   }

   public boolean close() {
      Shell shell = this.getShell();
      if (this.boundsPreference != null && shell != null && !shell.isDisposed() && !shell.getMaximized() && !shell.getMinimized()) {
         PreferenceConverter.setValue(PreferenceLoader.getPreferenceStore(), this.boundsPreference, shell.getBounds());
      }

      return super.close();
   }

   protected String getAcceptText() {
      return SResources.getString("b.ok");
   }

   protected void configureShell(Shell shell) {
      super.configureShell(shell);
      shell.setImages(VersionInfo.getProgramIcons());
      shell.setText(this.title);
   }

   protected Control createContents(Composite parent) {
      Control contents = super.createContents(parent);
      if (this.tone == Tone.DANGER && this.getButton(IDialogConstants.CANCEL_ID) != null) {
         this.getButton(IDialogConstants.CANCEL_ID).setFocus();
      }

      return contents;
   }

   // Returns the part for the content, below the header.
   protected Control createDialogArea(Composite parent) {
      if (!this.heading.isEmpty()) {
         this.createHeader(parent);
         createLine(parent, 1);
      }

      Composite composite = (Composite)super.createDialogArea(parent);
      composite.setLayout(WidgetFactory.createGridLayout(2, MARGIN, 14, 10, 8, false));
      return composite;
   }

   protected void createHeader(Composite parent) {
      Composite header = new Composite(parent, SWT.NONE);
      header.setLayout(WidgetFactory.createGridLayout(2, MARGIN, 12, 12, 0, false));
      header.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      Color background = header.getDisplay().getSystemColor(SWT.COLOR_LIST_BACKGROUND);
      Color foreground = header.getDisplay().getSystemColor(SWT.COLOR_LIST_FOREGROUND);
      header.setBackground(background);
      header.setBackgroundMode(SWT.INHERIT_DEFAULT);
      this.iconCanvas = createIconCanvas(header);
      this.iconCanvas.addPaintListener(event -> this.paintIcon(event.gc));
      this.headingLabel = this.createHeaderLabel(header, SWT.END);
      this.headingLabel.setFont(JFaceResources.getHeaderFont());
      this.headingLabel.setForeground(foreground);
      this.setHeaderText(this.headingLabel, this.heading);
      Button button = this.createHeaderButton(header);
      if (button != null) {
         button.setLayoutData(new GridData(SWT.END, SWT.CENTER, false, false, 1, 2));
         ((GridLayout)header.getLayout()).numColumns = 3;
      }

      this.subheadingLabel = this.createHeaderLabel(header, SWT.BEGINNING);
      this.subheadingLabel.setForeground(mix(foreground, background, 65));
      this.setHeaderText(this.subheadingLabel, this.subheading);
   }

   // The button at the right of the header, if the window has one.
   protected Button createHeaderButton(Composite header) {
      return null;
   }

   // This label shortens a text that does not fit, such as the name of a file.
   private CLabel createHeaderLabel(Composite header, int verticalAlignment) {
      CLabel label = new CLabel(header, SWT.NONE);
      label.setMargins(0, 0, 0, 0);
      label.setBackground(header.getBackground());
      label.setLayoutData(new GridData(SWT.FILL, verticalAlignment, true, true));
      return label;
   }

   private void setHeaderText(CLabel label, String text) {
      label.setText(escape(text));
      int width = label.computeSize(SWT.DEFAULT, SWT.DEFAULT).x;
      int maximum = this.convertWidthInCharsToPixels(MAX_HEADER_CHARS);
      if (width > maximum) {
         ((GridData)label.getLayoutData()).widthHint = maximum;
         label.setToolTipText(escape(text));
      }
   }

   private static Canvas createIconCanvas(Composite header) {
      Canvas canvas = new Canvas(header, SWT.NO_FOCUS | SWT.DOUBLE_BUFFERED);
      GridData gridData = new GridData(SWT.BEGINNING, SWT.CENTER, false, false, 1, 2);
      gridData.widthHint = ICON_SIZE;
      gridData.heightHint = ICON_SIZE;
      canvas.setLayoutData(gridData);
      return canvas;
   }

   // The round icon of these headers, for one that is not in a window. It takes two rows.
   // It is gray while it is disabled.
   public static Canvas createDisc(Composite header, Tone tone, DialogIcon icon) {
      Canvas canvas = createIconCanvas(header);
      Color disabled = mix(header.getForeground(), header.getBackground(), 45);
      canvas.addPaintListener(event -> paintDisc(event.gc, canvas.isEnabled() ? new Color(tone.rgb) : disabled, icon));
      return canvas;
   }

   private static void paintDisc(GC gc, Color color, DialogIcon icon) {
      gc.setAntialias(SWT.ON);
      gc.setBackground(color);
      gc.fillOval(0, 0, ICON_SIZE, ICON_SIZE);
      if (icon != null) {
         int size = ICON_SIZE / 2 + 2;
         icon.draw(gc, (ICON_SIZE - size) / 2, (ICON_SIZE - size) / 2, size, gc.getDevice().getSystemColor(SWT.COLOR_WHITE), 1.8F);
      }
   }

   private void paintIcon(GC gc) {
      paintDisc(gc, new Color(this.tone.rgb), this.icon);
      if (this.icon == null && !this.heading.isEmpty()) {
         Color white = gc.getDevice().getSystemColor(SWT.COLOR_WHITE);
         String initial = this.heading.substring(0, this.heading.offsetByCodePoints(0, 1)).toUpperCase();
         gc.setForeground(white);
         gc.setFont(JFaceResources.getHeaderFont());
         Point size = gc.textExtent(initial, SWT.DRAW_TRANSPARENT);
         gc.drawText(initial, (ICON_SIZE - size.x) / 2, (ICON_SIZE - size.y) / 2, SWT.DRAW_TRANSPARENT);
      }
   }

   protected Control createButtonBar(Composite parent) {
      createLine(parent, 1);
      Composite row = new Composite(parent, SWT.NONE);
      row.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      this.createButtonBarStart(row);
      row.setLayout(WidgetFactory.createGridLayout(row.getChildren().length + 1, 0, 0, 0, 0, false));
      Composite buttonBar = (Composite)super.createButtonBar(row);
      ((GridLayout)buttonBar.getLayout()).marginWidth = MARGIN;
      buttonBar.setLayoutData(new GridData(SWT.END, SWT.CENTER, true, false));
      return buttonBar;
   }

   // For what goes at the left of the buttons.
   protected void createButtonBarStart(Composite row) {
   }

   protected Button createStartButton(Composite row, String labelKey, Runnable action) {
      Button button = new Button(row, SWT.PUSH);
      button.setText(SResources.getString(labelKey));
      this.setButtonLayoutData(button);
      ((GridData)button.getLayoutData()).horizontalIndent = row.getChildren().length == 1 ? MARGIN : 8;
      button.addListener(SWT.Selection, event -> action.run());
      return button;
   }

   protected void createButtonsForButtonBar(Composite parent) {
      boolean danger = this.tone == Tone.DANGER;
      this.createButton(parent, IDialogConstants.OK_ID, this.getAcceptText(), !danger);
      this.createButton(parent, IDialogConstants.CANCEL_ID, SResources.getString("b.cancel"), danger);
   }

   protected static void createLine(Composite parent, int columns) {
      new Label(parent, SWT.SEPARATOR | SWT.HORIZONTAL).setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, columns, 1));
   }

   // The labels of the fields have no colon in these windows.
   public static String getLabelText(String key) {
      return SResources.getString(key).replaceFirst("\\s*:\\s*$", "");
   }

   protected Label createTitle(Composite composite, String text, int columns) {
      Label label = new Label(composite, SWT.NONE);
      label.setText(escape(text));
      label.setFont(JFaceResources.getFontRegistry().getBold(JFaceResources.DIALOG_FONT));
      GridData gridData = new GridData(SWT.FILL, SWT.CENTER, true, false, columns, 1);
      gridData.verticalIndent = 2;
      label.setLayoutData(gridData);
      return label;
   }

   protected Label createLabel(Composite composite, String labelKey) {
      Label label = new Label(composite, SWT.NONE);
      label.setText(getLabelText(labelKey));
      return label;
   }

   // A gray box in the two columns of the content, for what is only shown. It has two columns too.
   public static Composite createPanel(Composite parent, DialogIcon panelIcon, String panelTitle) {
      Composite panel = new Composite(parent, SWT.NONE);
      panel.setLayout(WidgetFactory.createGridLayout(2, 12, 10, 20, 10, true));
      GridData gridData = new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1);
      gridData.verticalIndent = 6;
      panel.setLayoutData(gridData);
      Color foreground = panel.getForeground();
      Color background = parent.getBackground();
      panel.setBackground(mix(foreground, background, 5));
      panel.setBackgroundMode(SWT.INHERIT_DEFAULT);
      Color borderColor = mix(foreground, background, 18);
      panel.addPaintListener(event -> {
         Point size = panel.getSize();
         event.gc.setForeground(borderColor);
         event.gc.drawRectangle(0, 0, size.x - 1, size.y - 1);
      });
      Composite titleRow = new Composite(panel, SWT.NONE);
      titleRow.setLayout(WidgetFactory.createGridLayout(2, 0, 0, 6, 0, false));
      titleRow.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1));
      panelIcon.createCanvas(titleRow, 16, mix(foreground, background, 70));
      Label titleLabel = new Label(titleRow, SWT.NONE);
      titleLabel.setText(escape(panelTitle));
      titleLabel.setFont(JFaceResources.getFontRegistry().getBold(JFaceResources.DIALOG_FONT));
      return panel;
   }

   protected void createPanelValue(Composite panel, String labelKey, String value) {
      Composite cell = new Composite(panel, SWT.NONE);
      cell.setLayout(WidgetFactory.createGridLayout(1, 0, 0, 0, 1, false));
      cell.setLayoutData(new GridData(SWT.FILL, SWT.BEGINNING, true, false));
      this.createLabel(cell, labelKey).setForeground(mix(panel.getForeground(), panel.getBackground(), 70));
      this.createWrappedLabel(cell, value, 25, 1);
   }

   protected Spinner createSpinner(Composite composite, int minimum, int maximum, int value, Runnable listener) {
      Spinner spinner = new Spinner(composite, SWT.BORDER);
      spinner.setMaximum(maximum);
      spinner.setMinimum(minimum);
      spinner.setSelection(value);
      GridData gridData = new GridData();
      gridData.widthHint = this.convertWidthInCharsToPixels(8);
      spinner.setLayoutData(gridData);
      spinner.addListener(SWT.Modify, event -> listener.run());
      return spinner;
   }

   // A slider and a number, which move together. The slider can have a shorter range, for the usual values.
   protected Spinner createScale(Composite composite, int minimum, int maximum, int scaleMinimum, int scaleMaximum, int value, Runnable listener) {
      Composite row = this.createRow(composite, 2);
      Scale scale = new Scale(row, SWT.HORIZONTAL);
      GridData gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
      gridData.widthHint = this.convertWidthInCharsToPixels(35);
      scale.setLayoutData(gridData);
      // A slider has no negative values.
      scale.setMaximum(scaleMaximum - scaleMinimum);
      scale.setPageIncrement(Math.max(1, (scaleMaximum - scaleMinimum) / 20));
      scale.setSelection(value - scaleMinimum);
      Spinner spinner = this.createSpinner(row, minimum, maximum, value, listener);
      scale.addListener(SWT.Selection, event -> spinner.setSelection(scale.getSelection() + scaleMinimum));
      spinner.addListener(SWT.Modify, event -> {
         int position = Math.max(0, Math.min(scale.getMaximum(), spinner.getSelection() - scaleMinimum));
         if (scale.getSelection() != position) {
            scale.setSelection(position);
         }
      });
      return spinner;
   }

   protected Composite createRow(Composite composite, int columns) {
      Composite row = new Composite(composite, SWT.NONE);
      row.setLayout(WidgetFactory.createGridLayout(columns, 0, 0, 8, 0, false));
      row.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      return row;
   }

   protected Label createWrappedLabel(Composite composite, String text, int widthInChars, int columns) {
      Label label = new Label(composite, SWT.WRAP);
      label.setText(escape(text));
      GridData gridData = new GridData(SWT.FILL, SWT.CENTER, true, false, columns, 1);
      gridData.widthHint = this.convertWidthInCharsToPixels(widthInChars);
      label.setLayoutData(gridData);
      return label;
   }

   // The colors come from the system, which can have a dark theme.
   public static Color mix(Color foreground, Color background, int percent) {
      return new Color(
         (foreground.getRed() * percent + background.getRed() * (100 - percent)) / 100,
         (foreground.getGreen() * percent + background.getGreen() * (100 - percent)) / 100,
         (foreground.getBlue() * percent + background.getBlue() * (100 - percent)) / 100
      );
   }

   // A label takes "&" as the mark of a shortcut key, and a name can have one.
   public static String escape(String text) {
      return text.replace("&", "&&");
   }

   public static String format(String key, String... values) {
      String text = SResources.getString(key);

      for (int i = 0; i < values.length; i++) {
         text = text.replace("{" + i + "}", values[i]);
      }

      return text;
   }
}

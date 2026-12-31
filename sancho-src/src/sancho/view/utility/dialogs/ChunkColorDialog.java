package sancho.view.utility.dialogs;

import java.util.LinkedHashMap;
import java.util.Map;
import org.eclipse.jface.preference.ColorSelector;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.transfer.ChunkCanvas;
import sancho.view.transfer.ChunkImageData;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;

/** The colors of the bars with the chunks of the downloads and clients. */
public class ChunkColorDialog extends HeaderDialog {
   private final Map<String, ColorSelector> selectors = new LinkedHashMap<>();

   public ChunkColorDialog(Shell shell) {
      super(shell, SResources.getString("dlg.chunks"));
      this.setHeader(DialogIcon.PALETTE, SResources.getString("dlg.chunks"), SResources.getString("dlg.chunks.info"));
   }

   protected String getAcceptText() {
      return SResources.getString("b.save");
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      composite.setLayout(WidgetFactory.createGridLayout(2, MARGIN, 14, 28, 10, true));
      this.createGroup(composite, "l.file", 1, 2, "fileCColor1", "fileCColor2", "fileCColor3", "fileAColor0", "fileIRGB");
      this.createGroup(composite, "l.client", 1, 2, "clientCColor2", "clientAColor0", "clientAColor1", "clientAColor2");
      createLine(composite, 2);
      this.createGroup(composite, "dlg.chunks.progress", 2, 6, "progress1", "progress2", "text");
      return composite;
   }

   private void createGroup(Composite composite, String titleKey, int span, int columns, String... names) {
      Composite group = new Composite(composite, SWT.NONE);
      group.setLayout(WidgetFactory.createGridLayout(columns, 0, 0, 12, 6, false));
      group.setLayoutData(new GridData(SWT.FILL, SWT.BEGINNING, true, false, span, 1));
      this.createTitle(group, SResources.getString(titleKey), columns);

      for (String name : names) {
         Label label = new Label(group, SWT.NONE);
         label.setText(SResources.getString("dlg.chunks." + name));
         label.setLayoutData(new GridData(columns == 2 ? SWT.FILL : SWT.BEGINNING, SWT.CENTER, columns == 2, false));
         ColorSelector selector = new ColorSelector(group);
         selector.setColorValue(PreferenceLoader.loadRGB(getPreference(name)));
         selector.getButton().setToolTipText(label.getText());
         this.selectors.put(name, selector);
      }
   }

   private static String getPreference(String name) {
      return "chunk" + name.substring(0, 1).toUpperCase() + name.substring(1);
   }

   protected void okPressed() {
      this.selectors.forEach((name, selector) -> PreferenceLoader.setRGB(getPreference(name), selector.getColorValue()));
      PreferenceLoader.saveStore();
      ChunkCanvas.loadColors();
      ChunkImageData.loadColors();
      super.okPressed();
   }
}

package sancho.view.utility.dialogs;

import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Link;
import org.eclipse.swt.widgets.Shell;
import sancho.core.Sancho;
import sancho.utility.VersionInfo;
import sancho.view.utility.SResources;
import sancho.view.utility.WebLauncher;

public class AboutDialog extends DetailDialog {
   // The part of the picture with the logo and the name.
   private static final int PICTURE_HEIGHT = 150;

   public AboutDialog(Shell shell) {
      super(shell, SResources.getString("dlg.about.title"), 0, false);
   }

   protected Control createDialogArea(Composite parent) {
      this.createPicture(parent);
      createLine(parent, 1);
      Composite composite = (Composite)super.createDialogArea(parent);
      Label nameLabel = new Label(composite, SWT.NONE);
      nameLabel.setText("Sancho " + VersionInfo.getVersion());
      nameLabel.setFont(JFaceResources.getHeaderFont());
      Link link = new Link(composite, SWT.NONE);
      link.setText("<a>" + VersionInfo.getHomePage() + "</a>");
      link.addListener(SWT.Selection, event -> WebLauncher.openLink(VersionInfo.getHomePage()));
      Composite authors = createFacts(composite, 2);
      ((GridData)authors.getLayoutData()).verticalIndent = 6;
      setFact(this.createFact(authors, SResources.getString("dlg.about.code"), 1), "Rutger Ovidius");
      setFact(this.createFact(authors, SResources.getString("dlg.about.graphics"), 1), "Bruce Thomas");
      Composite panel = this.createPanel(composite, DialogIcon.CLIENT, SResources.getString("dlg.about.computer"));
      Runtime runtime = Runtime.getRuntime();
      this.createPanelFact(panel, "dlg.about.system", System.getProperty("os.name"));
      this.createPanelFact(panel, "SWT", VersionInfo.getSWTPlatform() + "-" + SWT.getVersion());
      this.createPanelFact(panel, "dlg.about.processors", String.valueOf(runtime.availableProcessors()));
      this.createPanelFact(panel, "dlg.about.uptime", Sancho.getUptime());
      this.createPanelFact(panel, "dlg.about.memory", formatMemory(runtime.totalMemory()));
      this.createPanelFact(panel, "dlg.about.freeMemory", formatMemory(runtime.freeMemory()));
      return composite;
   }

   private void createPicture(Composite parent) {
      Image image = SResources.getImage("about");
      int width = image.getBounds().width;
      Canvas canvas = new Canvas(parent, SWT.NO_FOCUS | SWT.DOUBLE_BUFFERED);
      GridData gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
      gridData.widthHint = width;
      gridData.heightHint = PICTURE_HEIGHT;
      canvas.setLayoutData(gridData);
      canvas.addPaintListener(event -> {
         // A window wider than the picture, because of a big font, stretches it.
         event.gc.drawImage(image, 0, 0, width, PICTURE_HEIGHT, 0, 0, canvas.getSize().x, PICTURE_HEIGHT);
      });
   }

   private void createPanelFact(Composite panel, String key, String value) {
      setFact(this.createFact(panel, key.startsWith("dlg.") ? SResources.getString(key) : key, 1), value);
   }

   private static String formatMemory(long bytes) {
      return bytes / (1024 * 1024) + " MB";
   }
}

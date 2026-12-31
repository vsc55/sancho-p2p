package sancho.view.utility.dialogs;

import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CLabel;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Menu;
import org.eclipse.swt.widgets.MenuItem;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import sancho.model.mldonkey.enums.EnumNetwork;
import sancho.view.MainWindow;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;

/**
 * Base of the windows that show the details of something. The content has one column, of facts (a small name with its
 * value below, which can be copied), titles and tables. The only button is Close.
 */
public abstract class DetailDialog extends HeaderDialog {
   private static final String NO_VALUE = "-";
   private final int width;

   protected DetailDialog(Shell shell, String title, int width, boolean resizable) {
      super(shell, title);
      this.width = width;
      if (resizable) {
         this.setShellStyle(this.getShellStyle() | SWT.RESIZE | SWT.MAX);
      }
   }

   protected Point getInitialSize() {
      Point size = super.getInitialSize();
      return new Point(Math.max(this.width, size.x), size.y);
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      composite.setLayout(WidgetFactory.createGridLayout(1, MARGIN, 14, 0, 8, false));
      return composite;
   }

   protected void createButtonsForButtonBar(Composite parent) {
      this.createButton(parent, IDialogConstants.CANCEL_ID, SResources.getString("b.close"), true);
   }

   // For a window with tabs, which then are the only thing below the header.
   protected static CTabFolder createTabFolder(Composite composite) {
      composite.setLayout(WidgetFactory.createGridLayout(1, 0, 0, 0, 0, false));
      return UnderlineTabRenderer.createTabFolder(composite);
   }

   protected static Composite createPage(CTabFolder tabFolder, DialogIcon icon, String title) {
      CTabItem tab = new CTabItem(tabFolder, SWT.NONE);
      tab.setText(escape(title));
      UnderlineTabRenderer.setIcon(tab, icon);
      Composite page = new Composite(tabFolder, SWT.NONE);
      page.setLayout(WidgetFactory.createGridLayout(1, MARGIN, 14, 0, 8, false));
      tab.setControl(page);
      return page;
   }

   protected Label createTitle(Composite composite, String text) {
      return this.createTitle(composite, text, 1);
   }

   // For a table, which takes the space that is left. Its own size does not count: it can be wider than the screen.
   protected static Composite createTableArea(Composite composite, int height) {
      Composite area = new Composite(composite, SWT.NONE);
      area.setLayout(new FillLayout());
      GridData gridData = new GridData(SWT.FILL, SWT.FILL, true, true);
      gridData.widthHint = 100;
      gridData.heightHint = height;
      area.setLayoutData(gridData);
      return area;
   }

   // A long text to read or copy, which takes the space that is left.
   protected static Text createTextArea(Composite composite, String value, int height) {
      Text text = new Text(composite, SWT.MULTI | SWT.READ_ONLY | SWT.BORDER | SWT.H_SCROLL | SWT.V_SCROLL);
      text.setBackground(text.getDisplay().getSystemColor(SWT.COLOR_LIST_BACKGROUND));
      text.setFont(PreferenceLoader.loadFont("consoleFontData"));
      GridData gridData = new GridData(SWT.FILL, SWT.FILL, true, true);
      gridData.widthHint = 100;
      gridData.heightHint = height;
      text.setLayoutData(gridData);
      text.setText(value);
      return text;
   }

   protected static Composite createFacts(Composite composite, int columns) {
      Composite facts = new Composite(composite, SWT.NONE);
      facts.setLayout(WidgetFactory.createGridLayout(columns, 0, 0, 20, 10, true));
      facts.setLayoutData(new GridData(SWT.FILL, SWT.BEGINNING, true, false));
      return facts;
   }

   // The parent can also be a panel.
   protected CLabel createFact(Composite facts, String name, int columns) {
      Composite cell = new Composite(facts, SWT.NONE);
      cell.setLayout(WidgetFactory.createGridLayout(1, 0, 0, 0, 1, false));
      cell.setLayoutData(new GridData(SWT.FILL, SWT.BEGINNING, true, false, columns, 1));
      Label nameLabel = new Label(cell, SWT.NONE);
      nameLabel.setText(escape(name));
      nameLabel.setForeground(mix(facts.getForeground(), facts.getBackground(), 70));
      // This label shortens a value that does not fit, and then shows it in a tooltip.
      CLabel valueLabel = new CLabel(cell, SWT.NONE);
      valueLabel.setMargins(0, 0, 0, 0);
      valueLabel.setBackground(facts.getBackground());
      GridData gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
      gridData.widthHint = this.convertWidthInCharsToPixels(14);
      valueLabel.setLayoutData(gridData);
      createCopyMenu(valueLabel);
      return valueLabel;
   }

   // A file can have several hashes. The one of the BitTorrent network is of the torrent, not of the file, although it
   // also arrives as a SHA-1.
   protected Composite createFilePanel(Composite composite, EnumNetwork network, String... hashes) {
      String name = network == EnumNetwork.BT ? SResources.getString("dlg.infohash") : getLabelText("dd.f.hash");
      Composite panel = this.createPanel(composite, DialogIcon.FILE, SResources.getString("l.file"));

      for (String hash : hashes) {
         setFact(this.createFact(panel, name, 2), hash);
      }

      return panel;
   }

   protected static void setFact(CLabel valueLabel, String value) {
      if (!valueLabel.isDisposed() && !value.equals(valueLabel.getData())) {
         valueLabel.setData(value);
         valueLabel.setText(value.isEmpty() ? NO_VALUE : escape(value));
      }
   }

   private static void createCopyMenu(CLabel valueLabel) {
      Color background = valueLabel.getBackground();
      Color foreground = valueLabel.getForeground();
      Menu menu = new Menu(valueLabel);
      MenuItem copyItem = new MenuItem(menu, SWT.PUSH);
      copyItem.setText(SResources.getString("mi.copy"));
      copyItem.setImage(SResources.getImage("copy"));
      copyItem.addListener(SWT.Selection, event -> MainWindow.copyToClipboard((String)valueLabel.getData()));
      menu.addListener(SWT.Show, event -> {
         copyItem.setEnabled(valueLabel.getData() != null && !"".equals(valueLabel.getData()));
         valueLabel.setBackground(valueLabel.getDisplay().getSystemColor(SWT.COLOR_LIST_SELECTION));
         valueLabel.setForeground(valueLabel.getDisplay().getSystemColor(SWT.COLOR_LIST_SELECTION_TEXT));
      });
      menu.addListener(SWT.Hide, event -> {
         valueLabel.setBackground(background);
         valueLabel.setForeground(foreground);
      });
      valueLabel.setMenu(menu);
   }
}

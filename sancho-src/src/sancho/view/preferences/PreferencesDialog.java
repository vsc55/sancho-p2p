package sancho.view.preferences;

import java.util.ArrayList;
import java.util.List;
import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.StackLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Tree;
import org.eclipse.swt.widgets.TreeItem;
import sancho.core.Sancho;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.HeaderDialog;

/** The preferences of Sancho and, while it is connected, the options of the core. */
public class PreferencesDialog extends HeaderDialog {
   private static final int APPLY_ID = IDialogConstants.CLIENT_ID;
   private static final int NAVIGATION_WIDTH = 200;
   private static final int NAVIGATION_ROW_HEIGHT = 26;
   private static final int PAGE_WIDTH = 740;
   private static final int PAGE_HEIGHT = 470;
   // The window opens with the last page.
   private static String lastTitle = "";
   private final List<CPreferencePage> pages = new ArrayList<>();
   private CPreferencePage currentPage;
   private Composite pageArea;
   private boolean saved;

   public PreferencesDialog(Shell shell) {
      super(shell, SResources.getString("menu.tools.preferences"));
      this.setShellStyle(this.getShellStyle() | SWT.RESIZE | SWT.MAX);
      this.rememberBounds("preferencesWindowBounds");
      this.pages.add(new RootPreferencePage());
      this.pages.add(new DisplayPreferencePage());
      this.pages.add(new CertificatesPreferencePage());
      // The debug mode shows this page in all systems, but only Windows has a registry to change.
      if (SWT.getPlatform().equals("win32") || Sancho.debug) {
         this.pages.add(new WinRegPreferencePage());
      }

      if (Sancho.hasCollectionFactory()) {
         this.pages.add(MLDonkeyPreferencePage.createPages(Sancho.getCore().getOptionCollection()));
      }

      this.currentPage = this.pages.get(0);
      this.setHeader(this.currentPage.getIcon(), this.currentPage.getTitle(), this.currentPage.getInfo());
   }

   // Also true if the changes were applied and then the window was cancelled.
   public boolean wasSaved() {
      return this.saved;
   }

   protected String getAcceptText() {
      return SResources.getString("b.save");
   }

   protected Control createDialogArea(Composite parent) {
      Composite area = new Composite(parent, SWT.NONE);
      area.setLayout(WidgetFactory.createGridLayout(3, 0, 0, 0, 0, false));
      area.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
      Tree tree = new Tree(area, SWT.SINGLE | SWT.V_SCROLL | SWT.FULL_SELECTION);
      GridData gridData = new GridData(SWT.FILL, SWT.FILL, false, true);
      gridData.widthHint = NAVIGATION_WIDTH;
      gridData.heightHint = PAGE_HEIGHT;
      tree.setLayoutData(gridData);
      tree.addListener(SWT.MeasureItem, event -> event.height = Math.max(event.height, NAVIGATION_ROW_HEIGHT));
      tree.addListener(SWT.Selection, event -> this.showPage((CPreferencePage)event.item.getData()));
      new Label(area, SWT.SEPARATOR | SWT.VERTICAL).setLayoutData(new GridData(SWT.FILL, SWT.FILL, false, true));
      Composite right = new Composite(area, SWT.NONE);
      right.setLayout(WidgetFactory.createGridLayout(1, 0, 0, 0, 0, false));
      right.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
      this.createHeader(right);
      createLine(right, 1);
      this.pageArea = new Composite(right, SWT.NONE);
      this.pageArea.setLayout(new StackLayout());
      gridData = new GridData(SWT.FILL, SWT.FILL, true, true);
      gridData.widthHint = PAGE_WIDTH;
      gridData.heightHint = PAGE_HEIGHT;
      this.pageArea.setLayoutData(gridData);

      for (CPreferencePage page : this.pages) {
         this.createItem(new TreeItem(tree, SWT.NONE), page);
      }

      this.selectLast(tree, tree.getItems());
      if (tree.getSelectionCount() == 0) {
         tree.setSelection(tree.getItem(0));
      }

      this.showPage((CPreferencePage)tree.getSelection()[0].getData());
      return area;
   }

   private void createItem(TreeItem item, CPreferencePage page) {
      item.setText(page.getTitle());
      item.setData(page);

      for (CPreferencePage child : page.getChildren()) {
         this.createItem(new TreeItem(item, SWT.NONE), child);
      }

      item.setExpanded(true);
   }

   private void selectLast(Tree tree, TreeItem[] items) {
      for (TreeItem item : items) {
         if (item.getText().equals(lastTitle)) {
            tree.setSelection(item);
         }

         this.selectLast(tree, item.getItems());
      }
   }

   private void showPage(CPreferencePage page) {
      boolean created = page.isCreated();
      Composite control = page.getControl(this.pageArea);
      if (!created) {
         Dialog.applyDialogFont(control);
      }

      this.currentPage = page;
      lastTitle = page.getTitle();
      this.changeHeader(page.getIcon(), page.getTitle(), page.getInfo());
      ((StackLayout)this.pageArea.getLayout()).topControl = control;
      this.pageArea.layout();
   }

   protected void createButtonBarStart(Composite row) {
      this.createStartButton(row, "b.defaults", () -> this.currentPage.loadDefaults()).setToolTipText(SResources.getString("p.defaultsInfo"));
   }

   protected void createButtonsForButtonBar(Composite parent) {
      this.createButton(parent, APPLY_ID, SResources.getString("b.apply"), false);
      super.createButtonsForButtonBar(parent);
   }

   protected void buttonPressed(int buttonId) {
      if (buttonId == APPLY_ID) {
         this.save(this.pages);
      } else {
         super.buttonPressed(buttonId);
      }
   }

   protected void okPressed() {
      this.save(this.pages);
      super.okPressed();
   }

   private void save(List<CPreferencePage> savedPages) {
      for (CPreferencePage page : savedPages) {
         if (page.isCreated()) {
            page.save();
         }

         this.save(page.getChildren());
      }

      if (savedPages == this.pages) {
         this.saved = true;
         PreferenceLoader.saveStore();
      }
   }
}

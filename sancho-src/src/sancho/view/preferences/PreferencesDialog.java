package sancho.view.preferences;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.StackLayout;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.graphics.PaletteData;
import org.eclipse.swt.graphics.Rectangle;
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
   private static final int NAVIGATION_ICON_SIZE = 16;
   private static final int PAGE_WIDTH = 800;
   private static final int PAGE_HEIGHT = 470;
   // The window opens with the last page.
   private static String lastTitle = "";
   private final List<CPreferencePage> pages = new ArrayList<>();
   private CPreferencePage currentPage;
   private Composite pageArea;
   // Null without a connection.
   private MLDonkeyPreferenceStore coreStore;
   private boolean saved;
   private Tree tree;
   private Image space;
   private boolean updatePending;

   public PreferencesDialog(Shell shell) {
      super(shell, SResources.getString("menu.tools.preferences"));
      this.setShellStyle(this.getShellStyle() | SWT.RESIZE | SWT.MAX);
      this.rememberBounds("preferencesWindowBounds");
      this.pages.add(new RootPreferencePage());
      this.pages.add(new DisplayPreferencePage());
      this.pages.add(new CopiesPreferencePage(PreferenceLoader.getSettingsStore()));
      this.pages.add(new CertificatesPreferencePage());
      // The debug mode shows this page in all systems, but only Windows has a registry to change.
      if (SWT.getPlatform().equals("win32") || Sancho.debug) {
         this.pages.add(new WinRegPreferencePage());
      }

      if (Sancho.hasCollectionFactory()) {
         this.coreStore = new MLDonkeyPreferenceStore(Sancho.getCore().getOptionCollection());
         this.pages.add(MLDonkeyPreferencePage.createPages(this.coreStore));
      }

      this.listen(this.pages);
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
      this.tree = new Tree(area, SWT.SINGLE | SWT.V_SCROLL | SWT.FULL_SELECTION);
      GridData gridData = new GridData(SWT.FILL, SWT.FILL, false, true);
      gridData.widthHint = NAVIGATION_WIDTH;
      gridData.heightHint = PAGE_HEIGHT;
      this.tree.setLayoutData(gridData);
      this.tree.addListener(SWT.MeasureItem, event -> event.height = Math.max(event.height, NAVIGATION_ROW_HEIGHT));
      this.tree.addListener(SWT.Selection, event -> this.showPage((CPreferencePage)event.item.getData()));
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

      this.space = createSpace(this.tree);
      this.tree.addListener(SWT.Dispose, event -> this.space.dispose());
      Color iconColor = Tone.NORMAL.getColor(this.tree.getBackground());
      this.tree.addListener(SWT.PaintItem, event -> {
         CPreferencePage page = (CPreferencePage)event.item.getData();
         if (page != null) {
            Rectangle bounds = ((TreeItem)event.item).getImageBounds(0);
            int y = bounds.y + (bounds.height - NAVIGATION_ICON_SIZE) / 2;
            page.getIcon().draw(event.gc, bounds.x, y, NAVIGATION_ICON_SIZE, iconColor, 2);
         }
      });

      this.updateItems();
      this.selectLast(this.tree.getItems());
      if (this.tree.getSelectionCount() == 0) {
         this.tree.setSelection(this.tree.getItem(0));
      }

      this.showPage((CPreferencePage)this.tree.getSelection()[0].getData());
      return area;
   }

   // An empty image, for the tree to leave the space where the icon is drawn.
   private static Image createSpace(Tree tree) {
      ImageData imageData = new ImageData(NAVIGATION_ICON_SIZE, NAVIGATION_ICON_SIZE, 24, new PaletteData(0xFF0000, 0xFF00, 0xFF));
      imageData.alphaData = new byte[NAVIGATION_ICON_SIZE * NAVIGATION_ICON_SIZE];
      return new Image(tree.getDisplay(), imageData);
   }

   private void updateItems() {
      List<TreeItem> openedItems = new ArrayList<>();
      this.updateItems(null, this.pages, openedItems);
      // The parents first: GTK does not open an item while the one above it is closed.
      openedItems.forEach(item -> item.setExpanded(true));
   }

   // Adds the pages that are now visible and removes the ones that are not. Without a parent, the first level.
   private void updateItems(TreeItem parent, List<CPreferencePage> levelPages, List<TreeItem> openedItems) {
      List<CPreferencePage> visiblePages = levelPages.stream().filter(this::isShown).toList();
      TreeItem[] items = parent == null ? this.tree.getItems() : parent.getItems();
      for (TreeItem item : items) {
         if (!visiblePages.contains(item.getData())) {
            item.dispose();
         }
      }

      // The ones that the user closed stay closed.
      if (parent != null && items.length == 0 && !visiblePages.isEmpty()) {
         openedItems.add(parent);
      }

      for (int i = 0; i < visiblePages.size(); i++) {
         CPreferencePage page = visiblePages.get(i);
         int count = parent == null ? this.tree.getItemCount() : parent.getItemCount();
         TreeItem item = i >= count ? null : parent == null ? this.tree.getItem(i) : parent.getItem(i);
         if (item == null || item.getData() != page) {
            item = parent == null ? new TreeItem(this.tree, SWT.NONE, i) : new TreeItem(parent, SWT.NONE, i);
            item.setText(page.getTitle());
            item.setImage(this.space);
            item.setData(page);
         }

         this.updateItems(item, page.getChildren(), openedItems);
      }
   }

   // The current page stays, also if the core turns off its network meanwhile.
   private boolean isShown(CPreferencePage page) {
      return page.isVisible() || this.isCurrent(page);
   }

   private boolean isCurrent(CPreferencePage page) {
      return page == this.currentPage || page.getChildren().stream().anyMatch(this::isCurrent);
   }

   private void selectLast(TreeItem[] items) {
      for (TreeItem item : items) {
         if (item.getText().equals(lastTitle)) {
            this.tree.setSelection(item);
         }

         this.selectLast(item.getItems());
      }
   }

   private void listen(List<CPreferencePage> listenedPages) {
      for (CPreferencePage page : listenedPages) {
         page.setChangeListener(this::updateLater);
         this.listen(page.getChildren());
      }
   }

   // Once for all the values that change together, such as the default ones.
   private void updateLater() {
      if (!this.updatePending && this.tree != null && !this.tree.isDisposed()) {
         this.updatePending = true;
         this.tree.getDisplay().asyncExec(() -> {
            this.updatePending = false;
            this.update();
         });
      }
   }

   private void update() {
      if (!this.tree.isDisposed()) {
         this.updateItems();
         this.updateButtons();
      }
   }

   private void updateButtons() {
      boolean changes = hasChanges(this.pages);
      this.getButton(APPLY_ID).setEnabled(changes);
      this.getButton(IDialogConstants.OK_ID).setEnabled(changes);
   }

   private static boolean hasChanges(List<CPreferencePage> checkedPages) {
      return checkedPages.stream().anyMatch(page -> page.hasChanges() || hasChanges(page.getChildren()));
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
      this.updateButtons();
   }

   protected void buttonPressed(int buttonId) {
      if (buttonId == APPLY_ID) {
         this.save(this.pages);
         // The tree waits for the answer of the core.
         this.updateButtons();
         this.tellResult(this.getShell(), notesChanged -> {
            this.refresh(this.pages, notesChanged);
            this.update();
         });
      } else {
         super.buttonPressed(buttonId);
      }
   }

   protected void okPressed() {
      this.save(this.pages);
      this.tellResult(this.getParentShell(), notesChanged -> {
      });
      super.okPressed();
   }

   private void tellResult(Shell shell, Consumer<Boolean> whenKnown) {
      if (this.coreStore != null) {
         SavedOptions.tellResult(shell, this.coreStore.getOptionCollection(), this.coreStore.takePreviousValues(), whenKnown);
      }
   }

   // An option can be in two pages, and only one has the value that was saved.
   private void refresh(List<CPreferencePage> refreshedPages, boolean notesChanged) {
      for (CPreferencePage page : refreshedPages) {
         if (page.isCreated() && (notesChanged || page.isOutdated())) {
            page.refresh();
         }

         this.refresh(page.getChildren(), notesChanged);
      }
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

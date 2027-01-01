package sancho.view.search;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.eclipse.swt.SWT;
import org.eclipse.swt.accessibility.AccessibleAdapter;
import org.eclipse.swt.accessibility.AccessibleEvent;
import org.eclipse.swt.custom.CLabel;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.events.DisposeEvent;
import org.eclipse.swt.events.DisposeListener;
import org.eclipse.swt.events.KeyAdapter;
import org.eclipse.swt.events.KeyEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import sancho.core.ICore;
import sancho.core.Sancho;
import sancho.model.mldonkey.Network;
import sancho.model.mldonkey.enums.EnumNetwork;
import sancho.model.mldonkey.utility.SearchQuery;
import sancho.utility.MyObservable;
import sancho.utility.MyObserver;
import sancho.view.SearchTab;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.search.result.ResultViewFrame;
import sancho.view.utility.NoDuplicatesCombo;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.HeaderDialog;
import sancho.view.utility.dialogs.InfoButton;

public abstract class ASearchTab implements MyObserver {
   public static final int MARGIN = 12;
   private static final int LABEL_GAP = 4;
   // The fields take the width that there is, whatever the size of their texts.
   private static final int MIN_WIDTH = 40;
   protected static String S_NO_NETWORK = SResources.getString("s.m.noNetwork");
   protected static String S_ALL_NETWORKS = SResources.getString("s.m.all");
   protected Combo networkCombo;
   private List networkList = new ArrayList();
   protected Combo searchCombo;
   protected SearchTab searchTab;
   protected List tempList = new ArrayList();
   protected List searchComboList = new ArrayList();
   protected ResultViewFrame viewFrame;
   protected Combo searchTypeCombo;
   protected Combo fileTypeCombo;
   private final List<Combo> filterCombos = new ArrayList<>();

   public ASearchTab(ResultViewFrame resultViewFrame, SearchTab searchTab) {
      this.viewFrame = resultViewFrame;
      this.searchTab = searchTab;
      this.onConnect();
   }

   public void autoSearch(String searchText) {
      this.searchCombo.setText(searchText);
      this.performSearch();
   }

   public synchronized void addNetwork(SearchQuery query) {
      int index = this.networkCombo.getSelectionIndex();
      if (index >= 0 && index < this.networkList.size()) {
         EnumNetwork enumNetwork = (EnumNetwork)this.networkList.get(index);
         if (Sancho.hasCollectionFactory()) {
            Network network = Sancho.getCore().getNetworkCollection().getByEnum(enumNetwork);
            if (network != null) {
               query.setNetwork(network.getId());
            }
         }
      }
   }

   // A field with its name above, in one of the two columns or in both.
   private Composite createCell(Composite composite, int columns) {
      Composite cell = new Composite(composite, SWT.NONE);
      cell.setLayout(WidgetFactory.createGridLayout(1, 0, 0, 0, LABEL_GAP, false));
      cell.setLayoutData(new GridData(SWT.FILL, SWT.END, true, false, columns, 1));
      return cell;
   }

   // If the name does not fit, it is shortened and has a tooltip.
   private static void createLabel(Composite parent, String name) {
      CLabel label = new CLabel(parent, SWT.NONE);
      label.setMargins(0, 0, 0, 0);
      label.setText(HeaderDialog.escape(name));
      GridData gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
      gridData.widthHint = MIN_WIDTH;
      label.setLayoutData(gridData);
   }

   private static void setLayout(Combo combo, String name) {
      GridData gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
      gridData.widthHint = MIN_WIDTH;
      combo.setLayoutData(gridData);
      combo.getAccessible().addAccessibleListener(new AccessibleAdapter() {
         public void getName(AccessibleEvent event) {
            event.result = name;
         }
      });
   }

   protected Combo createCombo(Composite composite, int style, String labelKey, String[] items) {
      return this.createCombo(composite, style, labelKey, items, 1);
   }

   protected Combo createCombo(Composite composite, int style, String labelKey, String[] items, int columns) {
      String name = HeaderDialog.getLabelText(labelKey);
      Composite cell = this.createCell(composite, columns);
      createLabel(cell, name);
      return this.createFilterCombo(cell, style, name, items);
   }

   private Combo createFilterCombo(Composite parent, int style, String name, String[] items) {
      Combo combo = new Combo(parent, style | SWT.DROP_DOWN);
      setLayout(combo, name);
      combo.setItems(items);
      combo.select(0);
      combo.addListener(SWT.DefaultSelection, event -> this.performSearch());
      this.filterCombos.add(combo);
      return combo;
   }

   // The first item says that there is no filter. In a field where the user can type, it goes away to do it.
   protected Combo createOptionalCombo(Composite composite, int style, String labelKey, String noneKey, String... items) {
      Combo combo = this.createCombo(composite, style, labelKey, addNone(noneKey, items));
      makeOptional(combo);
      return combo;
   }

   protected static String[] addNone(String noneKey, String... items) {
      return Stream.concat(Stream.of(SResources.getString(noneKey)), Stream.of(items)).toArray(String[]::new);
   }

   private static void makeOptional(Combo combo) {
      if ((combo.getStyle() & SWT.READ_ONLY) == 0) {
         combo.addListener(SWT.FocusIn, event -> {
            if (getValue(combo).isEmpty()) {
               combo.setText("");
            }
         });
         combo.addListener(SWT.FocusOut, event -> {
            if (getValue(combo).isEmpty()) {
               combo.select(0);
            }
         });
      }
   }

   // Empty if there is no filter.
   protected static String getValue(Combo combo) {
      String text = combo.getText().trim();
      return text.equals(combo.getItem(0)) ? "" : text;
   }

   // The smallest and the largest one, in one row.
   protected Combo[] createRangeCombos(Composite composite, String labelKey, String minKey, String maxKey, String... items) {
      String name = HeaderDialog.getLabelText(labelKey);
      Composite cell = this.createCell(composite, 2);
      createLabel(cell, name);
      Composite row = new Composite(cell, SWT.NONE);
      row.setLayout(WidgetFactory.createGridLayout(3, 0, 0, LABEL_GAP * 2, 0, false));
      row.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      Combo minCombo = this.createFilterCombo(row, SWT.NONE, name + ", " + SResources.getString(minKey), addNone(minKey, items));
      new Label(row, SWT.NONE).setText("\u2013");
      Combo maxCombo = this.createFilterCombo(row, SWT.NONE, name + ", " + SResources.getString(maxKey), addNone(maxKey, items));
      makeOptional(minCombo);
      makeOptional(maxCombo);
      return new Combo[]{minCombo, maxCombo};
   }

   protected void createFileType(Composite composite, int columns) {
      String[] items = new String[]{
         "s.m.all", "s.m.audio", "s.m.video", "s.m.image", "s.m.document", "s.m.program", "s.m.archive", "s.m.cdimage", "s.m.emulecollection"
      };
      this.fileTypeCombo = this.createCombo(composite, SWT.READ_ONLY, "s.fileType", getStrings(items), columns);
   }

   protected Combo createIntegerCombo(Composite composite, String labelKey, String noneKey, String... items) {
      Combo combo = this.createOptionalCombo(composite, SWT.NONE, labelKey, noneKey, items);
      combo.addKeyListener(new KeyAdapter() {
         public void keyPressed(KeyEvent event) {
            switch (event.keyCode) {
               case 8:
               case 127:
               case 16777219:
               case 16777220:
                  return;
               default:
                  try {
                     Integer.parseInt(String.valueOf(event.character));
                  } catch (NumberFormatException notANumber) {
                     event.doit = false;
                  }
            }
         }
      });
      return combo;
   }

   protected Composite createMainComposite(CTabFolder folder) {
      Composite composite = new Composite(folder, 0);
      composite.setLayout(WidgetFactory.createGridLayout(2, MARGIN, MARGIN, MARGIN, 10, true));
      return composite;
   }

   protected void createNetworkCombo(Composite composite) {
      String name = HeaderDialog.getLabelText("s.network");
      Composite cell = this.createCell(composite, 1);
      createLabel(cell, name);
      this.networkCombo = new Combo(cell, SWT.DROP_DOWN | SWT.READ_ONLY);
      setLayout(this.networkCombo, name);
      this.syncNetworkCombo(true);
   }

   private static String[] getStrings(String... keys) {
      return Stream.of(keys).map(SResources::getString).toArray(String[]::new);
   }

   private Combo createSearchCombo(Composite composite, String labelKey, int columns, boolean hasHelp) {
      String name = HeaderDialog.getLabelText(labelKey);
      Composite cell = this.createCell(composite, columns);
      if (hasHelp) {
         Composite title = new Composite(cell, SWT.NONE);
         title.setLayout(WidgetFactory.createGridLayout(2, 0, 0, 5, 0, false));
         Label label = new Label(title, SWT.NONE);
         label.setText(HeaderDialog.escape(name));
         new InfoButton(title, SResources.getString("s.searchTipText"));
      } else {
         createLabel(cell, name);
      }

      NoDuplicatesCombo combo = new NoDuplicatesCombo(cell, SWT.DROP_DOWN);
      setLayout(combo, name);
      combo.addKeyListener(new KeyAdapter() {
         public void keyPressed(KeyEvent event) {
            if (event.character == '\r' || event.character == 16777296) {
               ASearchTab.this.performSearch();
               NoDuplicatesCombo combo = (NoDuplicatesCombo)event.widget;
               combo.add(combo.getText(), 0);
               combo.setText("");
            }
         }
      });
      this.searchComboList.add(combo);
      return combo;
   }

   protected void clearAllSearchCombos() {
      for (int i = 0; i < this.searchComboList.size(); i++) {
         Combo combo = (Combo)this.searchComboList.get(i);
         combo.removeAll();
      }
   }

   // The main field, with help about the words.
   protected void createMainSearchCombo(Composite composite, String labelKey, String prefKey) {
      this.searchCombo = this.createSavedSearchCombo(composite, labelKey, prefKey, 2, true);
   }

   protected Combo createSavedSearchCombo(Composite composite, String labelKey, String prefKey) {
      return this.createSavedSearchCombo(composite, labelKey, prefKey, 1, false);
   }

   private Combo createSavedSearchCombo(Composite composite, String labelKey, final String prefKey, int columns, boolean hasHelp) {
      Combo combo = this.createSearchCombo(composite, labelKey, columns, hasHelp);
      if (PreferenceLoader.loadBoolean("searchSaveEntries")) {
         combo.setItems(PreferenceLoader.loadStringArray(prefKey + ".sArray"));
      }

      combo.addDisposeListener(new DisposeListener() {
         public void widgetDisposed(DisposeEvent event) {
            Combo combo = (Combo)event.widget;
            if (PreferenceLoader.loadBoolean("searchSaveEntries")) {
               PreferenceLoader.setValue(prefKey + ".sArray", combo.getItems(), 25);
            } else {
               PreferenceLoader.getPreferenceStore().setValue(prefKey + ".sArray", "");
            }
         }
      });
      return combo;
   }

   protected void createSearchTypeCombo(Composite composite) {
      this.searchTypeCombo = this.createCombo(composite, SWT.READ_ONLY, "s.searchType", getStrings("s.st.remote", "s.st.local", "s.st.subscribe"));
   }

   public void createSeparator(Composite composite) {
      Label label = new Label(composite, 258);
      GridData gridData = new GridData(768);
      gridData.horizontalSpan = 2;
      label.setLayoutData(gridData);
   }

   public abstract Control createTab(CTabFolder folder);

   public abstract DialogIcon getIcon();

   public void clear() {
      for (Object combo : this.searchComboList) {
         if (((Combo)combo).isEnabled()) {
            ((Combo)combo).setText("");
         }
      }

      this.filterCombos.forEach(combo -> combo.select(0));
      this.networkCombo.select(this.networkCombo.getItemCount() - 1);
      this.setFocus();
   }

   // So that what the tabs have in common does not have to be filled again after a change of tab.
   public void copyFrom(ASearchTab other) {
      if (this.searchCombo.isEnabled() && other.searchCombo.isEnabled()) {
         this.searchCombo.setText(other.searchCombo.getText());
      }

      copySelection(other.networkCombo, this.networkCombo);
      copySelection(other.searchTypeCombo, this.searchTypeCombo);
      if (this.fileTypeCombo != null && other.fileTypeCombo != null) {
         copySelection(other.fileTypeCombo, this.fileTypeCombo);
      }
   }

   private static void copySelection(Combo source, Combo target) {
      int index = target.indexOf(source.getText());
      if (index != -1) {
         target.select(index);
      }
   }

   public abstract String getText();

   // Called when preferences are applied; subclasses that show preference-driven
   // widgets (e.g. the advanced tab's format list) refresh them here. Default: no-op.
   public void updateDisplay() {
   }

   public void onConnect() {
      if (Sancho.hasCollectionFactory()) {
         this.viewFrame.getCore().getNetworkCollection().addObserver(this);
         if (this.networkCombo != null) {
            this.syncNetworkCombo(true);
         }
      }
   }

   public void parseFileType(Combo combo, SearchQuery query) {
      String[] fileTypes = new String[]{
         "s.m.all", "s.m.audio", "s.m.video", "s.m.image", "s.m.document", "s.m.program", "s.m.archive", "s.m.cdimage", "s.m.emulecollection"
      };
      switch (combo.getSelectionIndex()) {
         case 1:
            query.setMedia("Audio");
            break;
         case 2:
            query.setMedia("Video");
            break;
         case 3:
            query.setMedia("Image");
            break;
         case 4:
            query.setMedia("Doc");
            break;
         case 5:
            query.setMedia("Pro");
            break;
         case 6:
            query.setMedia("Arc");
            break;
         case 7:
            query.setMedia("Iso");
            break;
         case 8:
            query.setMedia("EmuleCollection");
      }
   }

   public void parseSearchType(Combo combo, SearchQuery query) {
      switch (combo.getSelectionIndex()) {
         case 1:
            query.setLocalSearch();
            break;
         case 2:
            query.setSubscribeSearch();
      }
   }

   public abstract void performSearch();

   public boolean setFocus() {
      return this.searchCombo.setFocus();
   }

   public synchronized void syncNetworkCombo(boolean force) {
      // The connection can be lost meanwhile, and then Sancho.getCore() is null.
      ICore core = Sancho.getCore();
      boolean connected = core != null && core.getCollectionFactory() != null;
      boolean changed = false;
      if (!force) {
         this.tempList.clear();
         if (!connected) {
            return;
         }

         Network[] networks = core.getNetworkCollection().getNetworks();

         for (int i = 0; i < networks.length; i++) {
            Network network = networks[i];
            if (network.isEnabled() && network.isSearchable()) {
               this.tempList.add(network.getEnumNetwork());
            }
         }

         if (this.tempList.size() != this.networkList.size()) {
            changed = true;
         } else {
            for (int j = 0; j < this.tempList.size(); j++) {
               if (!this.networkList.contains(this.tempList.get(j))) {
                  changed = true;
                  break;
               }
            }

            if (!this.networkCombo.isEnabled() && this.tempList.size() == 1) {
               changed = true;
            }
         }
      }

      if (changed || force) {
         this.networkCombo.removeAll();
         this.networkList.clear();
         if (!connected) {
            return;
         }

         if (this.tempList.size() == 0) {
            Network[] networks = core.getNetworkCollection().getNetworks();

            for (int i = 0; i < networks.length; i++) {
               Network network = networks[i];
               if (network.isEnabled() && network.isSearchable()) {
                  this.tempList.add(network.getEnumNetwork());
               }
            }
         }

         for (int i = 0; i < this.tempList.size(); i++) {
            EnumNetwork enumNetwork = (EnumNetwork)this.tempList.get(i);
            this.networkList.add(enumNetwork);
            Network network = core.getNetworkCollection().getByEnum(enumNetwork);
            if (network != null) {
               this.networkCombo.add(network.getName());
            }
         }

         if (this.networkCombo.getItemCount() > 1) {
            this.networkCombo.add(S_ALL_NETWORKS);
         }

         this.networkCombo.select(this.networkCombo.getItemCount() - 1);
         if (!this.networkCombo.isEnabled()) {
            this.networkCombo.setEnabled(true);
         }

         if (!this.searchCombo.isEnabled()) {
            this.searchCombo.setText("");
            this.searchCombo.setEnabled(true);
         }

         if (!this.searchTab.isButtonEnabled()) {
            this.searchTab.setButtonEnabled(true);
         }
      }
   }

   public void update(MyObservable observable, Object data, int updateType) {
      if (this.networkCombo != null && !this.networkCombo.isDisposed()) {
         this.networkCombo.getDisplay().asyncExec(new Runnable() {
            public void run() {
               if (ASearchTab.this.networkCombo != null && !ASearchTab.this.networkCombo.isDisposed()) {
                  ICore core = Sancho.getCore();
                  if (core != null && core.getCollectionFactory() != null && core.getNetworkCollection().getEnabledAndSearchable() != 0) {
                     ASearchTab.this.syncNetworkCombo(false);
                  } else {
                     if (ASearchTab.this.searchCombo.isEnabled()) {
                        ASearchTab.this.searchCombo.setText(ASearchTab.S_NO_NETWORK);
                        ASearchTab.this.searchCombo.setEnabled(false);
                     }

                     if (ASearchTab.this.networkCombo.isEnabled()) {
                        ASearchTab.this.networkCombo.removeAll();
                        ASearchTab.this.networkCombo.setText(ASearchTab.S_NO_NETWORK);
                        ASearchTab.this.networkCombo.setEnabled(false);
                     }

                     if (ASearchTab.this.searchTab.isButtonEnabled()) {
                        ASearchTab.this.searchTab.setButtonEnabled(false);
                     }
                  }
               }
            }
         });
      }
   }

   public void dispose() {
      if (Sancho.hasCollectionFactory()) {
         this.viewFrame.getCore().getNetworkCollection().deleteObserver(this);
      }

      if (this.networkCombo != null && !this.networkCombo.isDisposed()) {
         this.networkCombo.dispose();
      }

      for (int i = 0; i < this.searchComboList.size(); i++) {
         Combo combo = (Combo)this.searchComboList.get(i);
         if (combo != null && !combo.isDisposed()) {
            combo.dispose();
         }
      }
   }
}

package sancho.view;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.custom.CTabFolder2Adapter;
import org.eclipse.swt.custom.CTabFolderEvent;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.custom.SashForm;
import org.eclipse.swt.custom.ScrolledComposite;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import sancho.view.search.ASearchTab;
import sancho.view.search.SearchTab_Advanced;
import sancho.view.search.SearchTab_Audio;
import sancho.view.search.SearchTab_Simple;
import sancho.view.search.SearchViewFrame;
import sancho.view.search.result.ResultTableContentProvider;
import sancho.view.search.result.ResultViewFrame;
import sancho.view.utility.AbstractTab;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.UnderlineTabRenderer;
import sancho.view.viewer.GView;

public class SearchTab extends AbstractTab {
   private static final int BUTTON_HEIGHT = 32;
   private static final int BUTTON_MARGIN = 12;
   private CTabFolder resultsCTabFolder;
   private ResultViewFrame resultViewFrame;
   private Button searchButton;
   private CTabFolder searchCTabFolder;
   private ASearchTab[] searchTabs;
   private ASearchTab shownSearch;
   private ScrolledComposite searchScroll;

   public SearchTab(MainWindow mainWindow, String name) {
      super(mainWindow, name);
   }

   protected void createContents(Composite parent) {
      String sashName = "searchSash";
      SashForm sashForm = WidgetFactory.createSashForm(parent, sashName);
      this.createViewFrames(sashForm);
      WidgetFactory.loadSashForm(sashForm, sashName);
   }

   public void onConnect() {
      super.onConnect();

      for (int i = 0; i < this.searchTabs.length; i++) {
         this.searchTabs[i].onConnect();
      }
   }

   public void updateDisplay() {
      super.updateDisplay();
      if (this.searchTabs != null) {
         for (int i = 0; i < this.searchTabs.length; i++) {
            this.searchTabs[i].updateDisplay();
         }
      }
   }

   public void dispose() {
      if (this.searchTabs != null) {
         for (int i = 0; i < this.searchTabs.length; i++) {
            this.searchTabs[i].dispose();
         }
      }

      super.dispose();
   }

   public void autoSearch(String text) {
      this.searchTabs[0].autoSearch(text);
   }

   private void createLeftSash(Composite parent) {
      this.searchScroll = new ScrolledComposite(parent, SWT.V_SCROLL);
      this.searchScroll.setExpandHorizontal(true);
      this.searchScroll.setExpandVertical(true);
      this.searchScroll.setShowFocusedControl(true);
      Composite content = new Composite(this.searchScroll, SWT.NONE);
      GridLayout gridLayout = WidgetFactory.createGridLayout(1, 0, 0, 0, 0, false);
      gridLayout.marginBottom = ASearchTab.MARGIN;
      content.setLayout(gridLayout);
      this.searchScroll.setContent(content);
      this.searchCTabFolder = UnderlineTabRenderer.createTabFolder(content);
      this.searchCTabFolder.setLayoutData(new GridData(SWT.FILL, SWT.BEGINNING, true, false));
      this.searchTabs = new ASearchTab[]{
         new SearchTab_Simple(this.resultViewFrame, this), new SearchTab_Advanced(this.resultViewFrame, this), new SearchTab_Audio(this.resultViewFrame, this)
      };

      for (int i = 0; i < this.searchTabs.length; i++) {
         CTabItem tabItem = new CTabItem(this.searchCTabFolder, 0);
         tabItem.setText(this.searchTabs[i].getText());
         UnderlineTabRenderer.setIcon(tabItem, this.searchTabs[i].getIcon());
         Control control = this.searchTabs[i].createTab(this.searchCTabFolder);
         if (i == 0) {
            tabItem.setControl(control);
         } else {
            // Without this, the Tab key goes through its fields, which are not seen.
            control.setVisible(false);
         }

         tabItem.setData("myControl", control);
         tabItem.setData(this.searchTabs[i]);
      }

      this.searchCTabFolder.addSelectionListener(new SelectionAdapter() {
         public void widgetSelected(SelectionEvent event) {
            CTabItem tabItem = (CTabItem)event.item;
            ASearchTab search = (ASearchTab)tabItem.getData();
            search.copyFrom(SearchTab.this.shownSearch);
            SearchTab.this.shownSearch = search;
            tabItem.setControl((Control)tabItem.getData("myControl"));

            for (int i = 0; i < SearchTab.this.searchCTabFolder.getItems().length; i++) {
               if (SearchTab.this.searchCTabFolder.getItems()[i] != tabItem) {
                  SearchTab.this.searchCTabFolder.getItems()[i].setControl(null);
               }
            }

            SearchTab.this.layoutSearch();
         }
      });
      this.searchCTabFolder.setSelection(0);
      this.shownSearch = this.searchTabs[0];
      this.createButtons(content);
      this.layoutSearch();
   }

   // The tabs do not have the same height. If it does not fit in the window, there is a scroll bar.
   private void layoutSearch() {
      Composite content = (Composite)this.searchScroll.getContent();
      this.searchScroll.setMinHeight(content.computeSize(SWT.DEFAULT, SWT.DEFAULT).y);
      content.layout();
   }

   private void createRightSash(CTabFolder tabFolder) {
      this.resultsCTabFolder = tabFolder;
      this.resultsCTabFolder.setData(this);
      this.resultsCTabFolder.addCTabFolder2Listener(new CTabFolder2Adapter() {
         public void close(CTabFolderEvent event) {
            CTabItem tabItem = (CTabItem)event.item;
            Control control = tabItem.getControl();
            if (control != null && !control.isDisposed()) {
               control.dispose();
            }
         }
      });
      this.resultsCTabFolder.addSelectionListener(new SelectionAdapter() {
         public void widgetSelected(SelectionEvent event) {
            CTabItem tabItem = (CTabItem)event.item;
            GView view = (GView)tabItem.getData("gView");
            if (view == null) {
               SearchTab.this.resultViewFrame.updateCLabelText(SResources.getString("t.search.results"));
            } else {
               ResultTableContentProvider contentProvider = (ResultTableContentProvider)view.getContentProvider();
               contentProvider.updateHeaderLabel();
            }
         }
      });
   }

   private void createButtons(Composite parent) {
      Composite buttons = new Composite(parent, SWT.NONE);
      buttons.setLayout(WidgetFactory.createGridLayout(2, ASearchTab.MARGIN, 0, 8, 0, false));
      buttons.setLayoutData(new GridData(SWT.FILL, SWT.BEGINNING, true, false));
      this.searchButton = this.createButton(buttons, "s.search", true);
      this.searchButton.setImage(SResources.getImage("search_complete"));
      this.searchButton.addListener(SWT.Selection, event -> this.getSearch().performSearch());
      this.createButton(buttons, "mi.clear", false).addListener(SWT.Selection, event -> this.getSearch().clear());
   }

   private Button createButton(Composite parent, String key, boolean grows) {
      Button button = new Button(parent, SWT.PUSH);
      button.setText(SResources.getString(key));
      GridData gridData = new GridData(SWT.FILL, SWT.CENTER, grows, false);
      gridData.heightHint = BUTTON_HEIGHT;
      gridData.widthHint = button.computeSize(SWT.DEFAULT, SWT.DEFAULT).x + BUTTON_MARGIN * 2;
      button.setLayoutData(gridData);
      return button;
   }

   protected void createViewFrames(SashForm sashForm) {
      SearchViewFrame searchViewFrame = new SearchViewFrame(sashForm, "tab.search", "tab.search.buttonSmall", this);
      this.addViewFrame(searchViewFrame);
      this.resultViewFrame = new ResultViewFrame(sashForm, "t.search.results", "tab.search.buttonSmall", this);
      this.addViewFrame(this.resultViewFrame);
      this.createLeftSash(searchViewFrame.getChildComposite());
      this.createRightSash(this.resultViewFrame.getCTabFolder());
      searchViewFrame.setSearchTabs(this.searchTabs);
   }

   public CTabFolder getCTabFolder() {
      return this.resultsCTabFolder;
   }

   private ASearchTab getSearch() {
      CTabItem tabItem = this.searchCTabFolder.getSelection();
      return (ASearchTab)tabItem.getData();
   }

   public boolean isButtonEnabled() {
      return this.searchButton != null && !this.searchButton.isDisposed() ? this.searchButton.isEnabled() : false;
   }

   public void setActive() {
      super.setActive();
      this.getSearch().setFocus();
   }

   public void setButtonEnabled(boolean enabled) {
      if (this.searchButton != null && !this.searchButton.isDisposed()) {
         this.searchButton.setEnabled(enabled);
      }
   }
}

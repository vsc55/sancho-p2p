package sancho.view.search;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import sancho.core.Sancho;
import sancho.model.mldonkey.utility.SearchQuery;
import sancho.view.SearchTab;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.search.result.ResultTab;
import sancho.view.search.result.ResultViewFrame;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DialogIcon;

public class SearchTab_Advanced extends ASearchTab2 {
   public SearchTab_Advanced(ResultViewFrame viewFrame, SearchTab searchTab) {
      super(viewFrame, searchTab);
   }

   public Control createTab(CTabFolder tabFolder) {
      Composite composite = this.createMainComposite(tabFolder);
      this.createMainSearchCombo(composite, "s.searchFor", "advancedSearchFor");
      this.createFileType(composite, 1);
      this.formatCombo = this.createOptionalCombo(composite, SWT.NONE, "s.format", "s.any", PreferenceLoader.loadStringArray("searchFormats"));
      this.createNetworkCombo(composite);
      this.createSearchTypeCombo(composite);
      this.createLimits(composite);
      composite.setData(this);
      return composite;
   }

   public DialogIcon getIcon() {
      return DialogIcon.SLIDERS;
   }

   public String getText() {
      return SResources.getString("s.tab.advanced");
   }

   // Re-read the format list when preferences are applied, so edits show up without a
   // restart. Keep whatever the user currently has typed/selected in the combo.
   public void updateDisplay() {
      if (this.formatCombo != null && !this.formatCombo.isDisposed()) {
         String current = this.formatCombo.getText();
         this.formatCombo.setItems(addNone("s.any", PreferenceLoader.loadStringArray("searchFormats")));
         this.formatCombo.setText(current);
      }
   }

   public void performSearch() {
      String searchText = this.searchCombo.getText();
      this.searchCombo.add(searchText, 0);
      if (!searchText.equals("") && Sancho.hasCollectionFactory()) {
         SearchQuery query = this.viewFrame.getCore().getCollectionFactory().getSearchQuery();
         query.setSearchString(searchText);
         this.parseFileType(this.fileTypeCombo, query);
         this.parseSearchType(this.searchTypeCombo, query);
         this.addLimitsToQuery(query);
         this.addNetwork(query);
         query.send();
         int searchId = query.getSearchId();
         this.setMinAvail(searchId);
         new ResultTab(this.viewFrame, this.searchTab.getCTabFolder(), this.searchTab, searchId, searchText);
         this.searchCombo.setText("");
      }
   }
}

package sancho.view.search;

import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import sancho.core.Sancho;
import sancho.model.mldonkey.utility.SearchQuery;
import sancho.view.SearchTab;
import sancho.view.search.result.ResultTab;
import sancho.view.search.result.ResultViewFrame;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DialogIcon;

public class SearchTab_Simple extends ASearchTab {
   public SearchTab_Simple(ResultViewFrame viewFrame, SearchTab searchTab) {
      super(viewFrame, searchTab);
   }

   public Control createTab(CTabFolder tabFolder) {
      Composite composite = this.createMainComposite(tabFolder);
      this.createMainSearchCombo(composite, "s.searchFor", "simpleSearchFor");
      this.createFileType(composite, 2);
      this.createNetworkCombo(composite);
      this.createSearchTypeCombo(composite);
      return composite;
   }

   public DialogIcon getIcon() {
      return DialogIcon.SEARCH;
   }

   public String getText() {
      return SResources.getString("s.tab.simple");
   }

   public void performSearch() {
      if (!this.searchCombo.getText().equals("")) {
         String searchText = this.searchCombo.getText();
         this.searchCombo.add(searchText, 0);
         if (Sancho.hasCollectionFactory()) {
            SearchQuery query = this.viewFrame.getCore().getCollectionFactory().getSearchQuery();
            query.setSearchString(searchText);
            this.addNetwork(query);
            this.parseFileType(this.fileTypeCombo, query);
            this.parseSearchType(this.searchTypeCombo, query);
            query.send();
            new ResultTab(this.viewFrame, this.searchTab.getCTabFolder(), this.searchTab, query.getSearchId(), searchText);
            this.searchCombo.setText("");
         }
      }
   }
}

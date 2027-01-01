package sancho.view.search;

import java.util.StringTokenizer;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import sancho.model.mldonkey.utility.SearchQuery;
import sancho.utility.SwissArmy;
import sancho.view.SearchTab;
import sancho.view.search.result.ResultViewFrame;

public abstract class ASearchTab2 extends ASearchTab {
   protected Combo formatCombo;
   protected Combo maxCombo;
   protected Combo minAvailCombo;
   protected Combo minCombo;
   protected Combo resultCombo;

   public ASearchTab2(ResultViewFrame resultViewFrame, SearchTab searchTab) {
      super(resultViewFrame, searchTab);
   }

   // The filters at the end of both tabs.
   protected void createLimits(Composite composite) {
      this.createSeparator(composite);
      Combo[] sizes = this.createRangeCombos(
         composite, "dd.f.size", "s.min", "s.max", "100 KB", "200 KB", "500 KB", "1 MB", "5 MB", "50 MB", "100 MB", "250 MB", "500 MB", "1 GB", "2 GB", "3 GB"
      );
      this.minCombo = sizes[0];
      this.maxCombo = sizes[1];
      this.minAvailCombo = this.createOptionalCombo(composite, SWT.NONE, "s.minAvail", "s.any", "3", "5", "10", "25", "50");
      this.resultCombo = this.createIntegerCombo(composite, "s.maxResults", "ac.noLimit", "50", "100", "200", "400");
   }

   protected void addLimitsToQuery(SearchQuery query) {
      if (!getValue(this.minCombo).isEmpty()) {
         query.setMinSize(this.parseSizeCombo(this.minCombo));
      }

      if (!getValue(this.maxCombo).isEmpty()) {
         query.setMaxSize(this.parseSizeCombo(this.maxCombo));
      }

      String maxResults = getValue(this.resultCombo);
      if (!maxResults.isEmpty()) {
         try {
            query.setMaxSearchResults(Integer.parseInt(maxResults));
         } catch (NumberFormatException notANumber) {
            query.setMaxSearchResults(100);
         }
      }

      String format = getValue(this.formatCombo);
      if (!format.isEmpty()) {
         query.setFormat(format);
      }
   }

   // The core does not have this filter.
   protected void setMinAvail(int searchId) {
      int minAvail;
      try {
         minAvail = Integer.parseInt(getValue(this.minAvailCombo));
      } catch (NumberFormatException notANumber) {
         minAvail = 0;
      }

      this.viewFrame.getCore().getResultCollection().setMinAvail(searchId, minAvail);
   }

   public long parseSizeCombo(Combo combo) {
      String size = "";
      String unit = "MB";
      StringTokenizer tokenizer = new StringTokenizer(combo.getText());
      size = tokenizer.nextToken();
      if (tokenizer.hasMoreTokens()) {
         unit = tokenizer.nextToken();
      }

      return SwissArmy.stringSizeToLong(size, unit);
   }
}

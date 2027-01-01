package sancho.view.search;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import sancho.core.Sancho;
import sancho.model.mldonkey.utility.SearchQuery;
import sancho.view.SearchTab;
import sancho.view.search.result.ResultTab;
import sancho.view.search.result.ResultViewFrame;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DialogIcon;

public class SearchTab_Audio extends ASearchTab2 {
   private Combo albumCombo;
   private Combo artistCombo;
   private Combo bitrateCombo;

   public SearchTab_Audio(ResultViewFrame viewFrame, SearchTab searchTab) {
      super(viewFrame, searchTab);
   }

   public Control createTab(CTabFolder tabFolder) {
      Composite composite = this.createMainComposite(tabFolder);
      this.createMainSearchCombo(composite, "s.a.title", "audioTitleSearchFor");
      this.artistCombo = this.createSavedSearchCombo(composite, "s.a.artist", "audioArtistSearchFor");
      this.albumCombo = this.createSavedSearchCombo(composite, "s.a.album", "audioAlbumSearchFor");
      this.bitrateCombo = this.createOptionalCombo(
         composite, SWT.READ_ONLY, "s.a.bitrate", "s.any", "32kb", "64kb", "96kb", "128kb", "160kb", "192kb", "256kb", "320kb"
      );
      this.formatCombo = this.createOptionalCombo(composite, SWT.NONE, "s.format", "s.any", "mp3", "ogg", "wav", "midi");
      this.createNetworkCombo(composite);
      this.createSearchTypeCombo(composite);
      this.createLimits(composite);
      composite.setData(this);
      return composite;
   }

   public DialogIcon getIcon() {
      return DialogIcon.MUSIC;
   }

   public String getText() {
      return SResources.getString("s.tab.audio");
   }

   public void performSearch() {
      String titleText = this.searchCombo.getText();
      String albumText = this.albumCombo.getText();
      String artistText = this.artistCombo.getText();
      String resultName = "";
      if (!titleText.equals("") || !artistText.equals("") || !albumText.equals("")) {
         if (Sancho.hasCollectionFactory()) {
            SearchQuery query = this.viewFrame.getCore().getCollectionFactory().getSearchQuery();
            if (!titleText.equals("")) {
               this.searchCombo.add(titleText, 0);
               query.setMp3Title(titleText);
               resultName = resultName + titleText;
            }

            if (!artistText.equals("")) {
               this.artistCombo.add(artistText, 0);
               query.setMp3Artist(artistText);
               if (resultName.length() > 0) {
                  resultName = resultName + "/";
               }

               resultName = resultName + artistText;
            }

            if (!albumText.equals("")) {
               this.albumCombo.add(albumText, 0);
               query.setMp3Album(albumText);
               if (resultName.length() > 0) {
                  resultName = resultName + "/";
               }

               resultName = resultName + albumText;
            }

            this.artistCombo.setText("");
            this.albumCombo.setText("");
            this.searchCombo.setText("");
            String bitrateText = getValue(this.bitrateCombo);
            if (!bitrateText.equals("")) {
               int bitrate;
               try {
                  bitrate = Integer.parseInt(bitrateText.substring(0, bitrateText.length() - 2));
               } catch (NumberFormatException notANumber) {
                  bitrate = 0;
               }

               query.setMp3Bitrate(String.valueOf(bitrate));
            }

            this.parseSearchType(this.searchTypeCombo, query);
            this.addLimitsToQuery(query);
            this.addNetwork(query);
            query.send();
            int searchId = query.getSearchId();
            this.setMinAvail(searchId);
            new ResultTab(this.viewFrame, this.searchTab.getCTabFolder(), this.searchTab, searchId, resultName);
         }
      }
   }
}

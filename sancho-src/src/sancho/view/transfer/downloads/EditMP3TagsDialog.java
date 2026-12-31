package sancho.view.transfer.downloads;

import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Spinner;
import org.eclipse.swt.widgets.Text;
import sancho.core.Sancho;
import sancho.model.mldonkey.File;
import sancho.model.mldonkey.utility.Format;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.FormDialog;

/** The tags of an MP3 file. */
public class EditMP3TagsDialog extends FormDialog {
   private static final int MAX_TRACK = 255;
   private static final String[] GENRES = new String[]{
      "Blues",
      "Classic Rock",
      "Country",
      "Dance",
      "Disco",
      "Funk",
      "Grunge",
      "Hip-Hop",
      "Jazz",
      "Metal",
      "New Age",
      "Oldies",
      "Other",
      "Pop",
      "R&B",
      "Rap",
      "Reggae",
      "Rock",
      "Techno",
      "Industrial",
      "Alternative",
      "Ska",
      "Death Metal",
      "Pranks",
      "Soundtrack",
      "Euro-Techno",
      "Ambient",
      "Trip-Hop",
      "Vocal",
      "Jazz+Funk",
      "Fusion",
      "Trance",
      "Classical",
      "Instrumental",
      "Acid",
      "House",
      "Game",
      "Sound Clip",
      "Gospel",
      "Noise",
      "Alt. Rock",
      "Bass",
      "Soul",
      "Punk",
      "Space",
      "Meditative",
      "Instrumental Pop",
      "Instrumental Rock",
      "Ethnic",
      "Gothic",
      "Darkwave",
      "Techno-Industrial",
      "Electronic",
      "Pop-Folk",
      "Eurodance",
      "Dream",
      "Southern Rock",
      "Comedy",
      "Cult",
      "Gangsta Rap",
      "Top 40",
      "Christian Rap",
      "Pop/Funk",
      "Jungle",
      "Native American",
      "Cabaret",
      "New Wave",
      "Psychedelic",
      "Rave",
      "Showtunes",
      "Trailer",
      "Lo-Fi",
      "Tribal",
      "Acid Punk",
      "Acid Jazz",
      "Polka",
      "Retro",
      "Musical",
      "Rock & Roll",
      "Hard Rock",
      "Folk",
      "Folk/Rock",
      "National Folk",
      "Swing",
      "Fast-Fusion",
      "Bebob",
      "Latin",
      "Revival",
      "Celtic",
      "Bluegrass",
      "Avantgarde",
      "Gothic Rock",
      "Progressive Rock",
      "Psychedelic Rock",
      "Symphonic Rock",
      "Slow Rock",
      "Big Band",
      "Chorus",
      "Easy Listening",
      "Acoustic",
      "Humour",
      "Speech",
      "Chanson",
      "Opera",
      "Chamber Music",
      "Sonata",
      "Symphony",
      "Booty Bass",
      "Primus",
      "Porn Groove",
      "Satire",
      "Slow Jam",
      "Club",
      "Tango",
      "Samba",
      "Folklore",
      "Ballad",
      "Power Ballad",
      "Rhythmic Soul",
      "Freestyle",
      "Duet",
      "Punk Rock",
      "Drum Solo",
      "A Cappella",
      "Euro-House",
      "Dance Hall",
      "Goa",
      "Drum & Bass",
      "Club-House",
      "Hardcore",
      "Terror",
      "Indie",
      "BritPop",
      "Negerpunk",
      "Polsk Punk",
      "Beat",
      "Christian Gangsta Rap",
      "Heavy Metal",
      "Black Metal",
      "Crossover",
      "Contemporary Christian",
      "Christian Rock",
      "Merengue",
      "Salsa",
      "Thrash Metal",
      "Anime",
      "JPop",
      "Synthpop"
   };
   private final File file;
   private Text title;
   private Text artist;
   private Text album;
   private Spinner trackNumber;
   private Text year;
   private Combo genre;
   private Text comment;

   public EditMP3TagsDialog(Shell shell, File file) {
      super(shell, SResources.getString("m.d.editMP3Tags"));
      this.file = file;
      this.setHeader(DialogIcon.MUSIC, SResources.getString("m.d.editMP3Tags"), file.getName());
   }

   protected String getAcceptText() {
      return SResources.getString("b.save");
   }

   protected void createFields(Composite composite) {
      Format format = this.file.getFormat();
      this.title = this.createText(composite, "dlg.mp3.title", format.getMP3Title(), SWT.NONE);
      this.artist = this.createText(composite, "dlg.mp3.artist", format.getMP3Artist(), SWT.NONE);
      this.album = this.createText(composite, "dlg.mp3.album", format.getMP3Album(), SWT.NONE);
      this.createLabel(composite, "dlg.mp3.track");
      Composite row = this.createRow(composite, 3);
      this.trackNumber = this.createSpinner(row, 0, Math.max(MAX_TRACK, format.getMP3TrackNum()), format.getMP3TrackNum());
      this.year = this.createText(row, "dlg.mp3.year", format.getMP3Year(), SWT.NONE);
      GridData gridData = new GridData();
      gridData.widthHint = this.convertWidthInCharsToPixels(8);
      this.year.setLayoutData(gridData);
      this.createLabel(composite, "dlg.mp3.genre");
      this.genre = new Combo(composite, SWT.READ_ONLY);
      this.genre.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      this.genre.setItems(GENRES);
      this.genre.setVisibleItemCount(15);
      this.genre.select(format.getMP3Genre());
      this.comment = this.createText(composite, "dd.f.comment", format.getMP3Comment(), SWT.NONE);
   }

   protected String validate() {
      return null;
   }

   protected void okPressed() {
      // A file without a genre has a number that is not in the list.
      int genreIndex = this.genre.getSelectionIndex();
      Object[] args = new Object[]{
         Integer.valueOf(this.file.getId()),
         this.title.getText(),
         this.artist.getText(),
         this.album.getText(),
         this.year.getText(),
         this.comment.getText(),
         Integer.valueOf(this.trackNumber.getSelection()),
         Integer.valueOf(genreIndex < 0 ? this.file.getFormat().getMP3Genre() : genreIndex)
      };
      Sancho.send((short)26, args);
      super.okPressed();
   }
}

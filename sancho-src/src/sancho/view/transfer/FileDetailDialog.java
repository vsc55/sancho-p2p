package sancho.view.transfer;

import java.util.Arrays;
import java.util.TreeSet;
import java.util.function.Consumer;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CLabel;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.List;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import sancho.core.Sancho;
import sancho.model.mldonkey.AccountCollection;
import sancho.model.mldonkey.ClientStats;
import sancho.model.mldonkey.File;
import sancho.model.mldonkey.Network;
import sancho.model.mldonkey.enums.EnumFileState;
import sancho.model.mldonkey.enums.EnumNetwork;
import sancho.utility.SwissArmy;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.transfer.clients.FileClientsViewFrame;
import sancho.view.transfer.fileComments.FileCommentsViewFrame;
import sancho.view.transfer.fileDialog.SubfilesViewFrame;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.DialogIcon;

/** The details of a download, in tabs: what is known of it, the names it can have, its comments and the files inside. */
public class FileDetailDialog extends AbstractDetailDialog {
   private static final int TABS_CHARS = 125;
   private static final int TABLE_HEIGHT = 200;
   private final File file;
   private final boolean openComments;
   private String fileName;
   private Button fileActionButton;
   private Button fileCancelButton;
   private CLabel clHash;
   private CLabel clSize;
   private CLabel clAge;
   private CLabel clSources;
   private Label chunksLabel;
   private CLabel clTransferred;
   private CLabel clRelativeAvail;
   private CLabel clLast;
   private CLabel clPriority;
   private CLabel clRate;
   private CLabel clETA;
   private CLabel clComment;
   private CLabel clRemaining;
   private CLabel clMagic;
   private List nameList;
   private Text renameText;
   private Button renameButton;
   private CTabItem clientsTab;
   private FileClientsViewFrame clientsViewFrame;
   private CTabItem namesTab;
   private CTabItem commentsTab;
   private FileCommentsViewFrame fileCommentsViewFrame;

   public FileDetailDialog(Shell shell, File file) {
      this(shell, file, false);
   }

   public FileDetailDialog(Shell shell, File file, boolean openComments) {
      super(shell, SResources.getString("dlg.download.title"), 760, true);
      this.file = file;
      this.openComments = openComments;
      this.fileName = file.getName();
      this.setHeader(DialogIcon.FILE, this.fileName, this.getOwnerText());
   }

   // The tabs need more width with the fonts of some Linux desktops.
   protected Point getInitialSize() {
      Point size = super.getInitialSize();
      return new Point(Math.max(size.x, this.convertWidthInCharsToPixels(TABS_CHARS)), size.y);
   }

   // Old cores have no owner, and a download can have no group.
   private String getOwnerText() {
      String id = String.valueOf(this.file.getId());
      if (this.file.getUser().isEmpty()) {
         return format("dlg.download.header", id);
      } else if (AccountCollection.isNoGroup(this.file.getGroup())) {
         return format("dlg.download.header.user", id, this.file.getUser());
      } else {
         return format("dlg.download.header.group", id, this.file.getUser(), this.file.getGroup());
      }
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      CTabFolder tabFolder = createTabFolder(composite);
      Composite generalPage = createPage(tabFolder, DialogIcon.INFO, SResources.getString("l.general"));
      this.createTransferFacts(generalPage);
      this.createChunkBars(generalPage);
      this.createFilePanel(generalPage);
      if (this.file.getEnumNetwork() == EnumNetwork.FILETP) {
         this.createMirrorRow(generalPage);
      }

      Composite clientsPage = createPage(tabFolder, DialogIcon.USERS, SResources.getString("l.clients"));
      this.clientsTab = tabFolder.getItem(tabFolder.getItemCount() - 1);
      this.clientsViewFrame = new FileClientsViewFrame(createTableArea(clientsPage, TABLE_HEIGHT), this.file, this::updateClientsTab);
      this.updateClientsTab();
      Composite namesPage = createPage(tabFolder, DialogIcon.LIST, SResources.getString("dd.f.alternativeFilenames"));
      this.namesTab = tabFolder.getItem(tabFolder.getItemCount() - 1);
      this.createNames(namesPage);
      tabFolder.setSelection(0);
      if (this.file.hasFileComments()) {
         Composite page = createPage(tabFolder, DialogIcon.CHAT, this.getCommentsText());
         this.commentsTab = tabFolder.getItem(tabFolder.getItemCount() - 1);
         this.fileCommentsViewFrame = new FileCommentsViewFrame(
            createTableArea(page, TABLE_HEIGHT), "l.fileComments", "tab.transfers.buttonSmall", null, this.file
         );
         if (this.openComments) {
            tabFolder.setSelection(this.commentsTab);
         }
      }

      if (this.file.getSubFileNames() != null) {
         Composite page = createPage(tabFolder, DialogIcon.FOLDER, SResources.getString("l.subFiles") + " (" + this.file.getSubFileNames().length + ")");
         new SubfilesViewFrame(createTableArea(page, TABLE_HEIGHT), "l.subFiles", "tab.transfers.buttonSmall", null, this.file);
      }

      this.updateLabels();
      this.file.addObserver(this);
      return composite;
   }

   private void updateClientsTab() {
      String count = this.clientsViewFrame.getConnected() + " / " + this.clientsViewFrame.getCount();
      this.clientsTab.setText(SResources.getString("l.clients") + " (" + count + ")");
   }

   private String getCommentsText() {
      return SResources.getString("l.fileComments") + " (" + this.file.getFileComments().length + ")";
   }

   private void createTransferFacts(Composite page) {
      this.createTitle(page, SResources.getString("dd.f.transferInformation"));
      Composite facts = createFacts(page, 4);
      this.clTransferred = this.createFact(facts, getLabelText("dd.f.transferred"), 1);
      this.clRemaining = this.createFact(facts, getLabelText("dd.f.remaining"), 1);
      this.clRate = this.createFact(facts, getLabelText("dd.f.rate"), 1);
      this.clETA = this.createFact(facts, getLabelText("dd.f.eta"), 1);
      this.clSources = this.createFact(facts, getLabelText("dd.f.sources"), 1);
      this.clRelativeAvail = this.createFact(facts, getLabelText("dd.f.availability"), 1);
      this.clPriority = this.createFact(facts, getLabelText("dd.f.priority"), 1);
      this.clLast = this.createFact(facts, getLabelText("dd.f.last"), 1);
   }

   // One bar for the file and, if it comes from several networks, one more for each of them.
   private void createChunkBars(Composite page) {
      this.chunksLabel = this.createChunkBar(page, "", null, this.file, null);
      Network[] networks = this.file.hasAvails() ? this.file.getAllAvailNetworks() : new Network[0];
      if (networks.length > 1) {
         for (Network network : networks) {
            if (network.isEnabled()) {
               this.createChunkBar(page, network.getName() + " (" + this.file.getAvails(network).length() + ")", null, this.file, network);
            }
         }
      }

      int[] ages = this.file.getChunkAges();
      if (SWT.getPlatform().equals("win32") && ages.length > 0 && ages.length < 1000) {
         Composite row = this.createRow(page, 2);
         this.createLabel(row, "dd.f.chunkAges");
         Combo combo = new Combo(row, SWT.READ_ONLY);
         combo.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));

         for (int i = 0; i < ages.length; i++) {
            combo.add(i + 1 + ": " + (ages[i] > 75000000 ? "-" : SwissArmy.calcStringOfSeconds((long)ages[i])));
         }

         combo.select(0);
      }
   }

   private void createFilePanel(Composite page) {
      Composite panel = this.createPanel(page, DialogIcon.FILE, SResources.getString("l.file"));
      this.clSize = this.createFact(panel, getLabelText("dd.f.size"), 1);
      this.clAge = this.createFact(panel, getLabelText("dd.f.age"), 1);
      this.clHash = this.createFact(panel, getLabelText("dd.f.hash"), 1);
      this.clMagic = this.createFact(panel, getLabelText("dd.f.magic"), 1);
      this.clComment = this.createFact(panel, getLabelText("dd.f.comment"), 2);
   }

   private void createMirrorRow(Composite page) {
      Composite row = this.createRow(page, 2);
      Text mirrorText = this.createActionText(row, "", "dd.f.addMirror", text -> {
         this.addMirror(text.getText());
         text.setText("");
      });
      mirrorText.setMessage(SResources.getString("dlg.mirror.header"));
   }

   private void createNames(Composite page) {
      Label label = new Label(page, SWT.WRAP);
      label.setText(SResources.getString("dlg.download.names"));
      this.nameList = new List(createTableArea(page, 100), SWT.BORDER | SWT.V_SCROLL | SWT.H_SCROLL | SWT.SINGLE);
      this.nameList.addListener(SWT.Selection, event -> this.renameText.setText(this.nameList.getSelection()[0]));
      Composite row = this.createRow(page, 2);
      this.renameText = this.createActionText(row, this.fileName, "b.rename", text -> this.renameFile());
      this.renameButton = (Button)row.getChildren()[1];
      this.renameText.addListener(SWT.Modify, event -> this.updateRenameButton());
      this.updateNames();
   }

   // The name that the file has now is always there: the core may not know any other.
   private void updateNames() {
      TreeSet<String> sortedNames = new TreeSet<>(String.CASE_INSENSITIVE_ORDER.thenComparing(String::compareTo));
      sortedNames.addAll(Arrays.asList(this.file.getNames()));
      sortedNames.add(this.fileName);
      String[] names = sortedNames.toArray(new String[0]);
      if (!Arrays.equals(names, this.nameList.getItems())) {
         this.nameList.setItems(names);
         this.nameList.setSelection(Arrays.asList(names).indexOf(this.renameText.getText()));
         this.namesTab.setText(SResources.getString("dd.f.alternativeFilenames") + " (" + names.length + ")");
      }
   }

   // A text with its button, which Enter presses while the text has the focus.
   private Text createActionText(Composite row, String value, String buttonKey, Consumer<Text> action) {
      Text text = new Text(row, SWT.BORDER);
      text.setFont(PreferenceLoader.loadFont("consoleFontData"));
      text.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      ((GridData)text.getLayoutData()).widthHint = 100;
      text.setText(value);
      Button button = new Button(row, SWT.PUSH);
      button.setText(SResources.getString(buttonKey));
      this.setButtonLayoutData(button);
      button.addListener(SWT.Selection, event -> action.accept(text));
      text.addListener(SWT.FocusIn, event -> this.getShell().setDefaultButton(button));
      text.addListener(SWT.FocusOut, event -> this.getShell().setDefaultButton(this.getButton(IDialogConstants.CANCEL_ID)));
      return text;
   }

   private void renameFile() {
      String newName = this.renameText.getText();
      if (!newName.isEmpty() && !newName.equals(this.file.getName())) {
         this.file.rename(newName);
      }
   }

   private void updateRenameButton() {
      String text = this.renameText.getText();
      this.renameButton.setEnabled(!text.isEmpty() && !text.equals(this.fileName));
   }

   public void addMirror(String mirror) {
      if (mirror != null && mirror.length() > 3) {
         Sancho.send((short)29, "mirror " + this.file.getId() + " " + mirror);
      }
   }

   protected void createButtonBarStart(Composite row) {
      Composite buttons = new Composite(row, SWT.NONE);
      buttons.setLayout(WidgetFactory.createGridLayout(2, MARGIN, 0, 8, 0, false));
      this.fileActionButton = new Button(buttons, SWT.PUSH);
      this.fileActionButton.addListener(SWT.Selection, event -> this.runFileAction());
      EnumFileState state = this.file.getFileStateEnum();
      if (state == EnumFileState.PAUSED || state == EnumFileState.DOWNLOADING || state == EnumFileState.QUEUED) {
         this.fileCancelButton = new Button(buttons, SWT.PUSH);
         this.fileCancelButton.setText(SResources.getString("dd.f.cancelFile"));
         this.setButtonLayoutData(this.fileCancelButton);
         this.fileCancelButton.addListener(SWT.Selection, event -> this.cancelFile());
      }

      this.updateButtons();
   }

   private void cancelFile() {
      if (CancelDownloadsDialog.ask(this.getShell(), java.util.List.of(this.file))) {
         this.file.setState(EnumFileState.CANCELLED);
      }
   }

   private void runFileAction() {
      EnumFileState state = this.file.getFileStateEnum();
      if (state == EnumFileState.PAUSED) {
         this.file.setState(EnumFileState.DOWNLOADING);
      } else if (state == EnumFileState.DOWNLOADING) {
         this.file.setState(EnumFileState.PAUSED);
      } else if (state == EnumFileState.DOWNLOADED) {
         String name = this.renameText.getText();
         this.file.saveFileAs(name.isEmpty() ? this.file.getName() : name);
      }
   }

   // The buttons follow the state reported by the core instead of changing on click:
   // the core can refuse a request, and then it sends no file update.
   private void updateButtons() {
      if (this.fileActionButton == null || this.fileActionButton.isDisposed()) {
         return;
      }

      EnumFileState state = this.file.getFileStateEnum();
      String key;
      if (state == EnumFileState.PAUSED || state == EnumFileState.QUEUED) {
         key = "dd.f.resumeFile";
      } else if (state == EnumFileState.DOWNLOADED || state == EnumFileState.SHARED) {
         key = "dd.f.commitFile";
      } else {
         key = "dd.f.pauseFile";
      }

      String text = SResources.getString(key);
      if (!text.equals(this.fileActionButton.getText())) {
         this.fileActionButton.setText(text);
         this.setButtonLayoutData(this.fileActionButton);
         this.fileActionButton.requestLayout();
      }

      this.fileActionButton
         .setEnabled(state == EnumFileState.PAUSED || state == EnumFileState.DOWNLOADING || state == EnumFileState.DOWNLOADED);
      if (this.fileCancelButton != null) {
         this.fileCancelButton
            .setEnabled(state == EnumFileState.PAUSED || state == EnumFileState.DOWNLOADING || state == EnumFileState.QUEUED);
      }
   }

   public void updateLabels() {
      this.updateName();
      this.updateButtons();
      setFact(this.clHash, this.file.getHash().toUpperCase());
      setFact(this.clSize, this.file.getSizeString());
      setFact(this.clAge, this.file.getAgeString());
      setFact(this.clSources, Integer.toString(this.file.getSources()));
      String chunks = format("dlg.amount", String.valueOf(this.file.getNumChunks()), String.valueOf(this.file.getChunks().length()));
      this.chunksLabel.setText(getLabelText("dd.f.chunks") + ": " + chunks);
      setFact(this.clTransferred, format("dlg.amount", this.file.getDownloadedString(), this.file.getSizeString()));
      setFact(this.clRelativeAvail, this.file.getRelativeAvail() + "%");
      setFact(this.clLast, this.file.getLastSeenString());
      setFact(this.clPriority, this.file.getPriorityString());
      setFact(this.clComment, this.file.getComment());
      setFact(this.clMagic, this.file.getMagic());
      setFact(this.clRemaining, this.file.getRemainingString());
      if (this.file.getFileStateEnum() != EnumFileState.PAUSED && this.file.getFileStateEnum() != EnumFileState.QUEUED) {
         setFact(this.clRate, ClientStats.toKBs(this.file.getRate() / 1000.0F, false));
      } else {
         setFact(this.clRate, this.file.getFileStateEnum().getName());
      }

      setFact(this.clETA, this.file.getEtaString());
   }

   // The text to rename follows the name of the file, unless the user has written another one.
   private void updateName() {
      String previousName = this.fileName;
      this.fileName = this.file.getName();
      this.setHeading(this.fileName);
      this.setSubheading(this.getOwnerText());
      if (!this.fileName.equals(previousName) && this.renameText.getText().equals(previousName)) {
         this.renameText.setText(this.fileName);
      }

      this.updateNames();
      this.updateRenameButton();
   }

   public void updateViews() {
      if (this.fileCommentsViewFrame != null) {
         this.commentsTab.setText(this.getCommentsText());
         this.fileCommentsViewFrame.getGView().refresh();
      }
   }

   public boolean close() {
      this.file.deleteObserver(this);
      return super.close();
   }
}

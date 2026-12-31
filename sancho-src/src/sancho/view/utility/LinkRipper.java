package sancho.view.utility;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.ArrayList;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.IMenuListener;
import org.eclipse.jface.action.IMenuManager;
import org.eclipse.jface.action.MenuManager;
import org.eclipse.jface.action.Separator;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.dnd.DropTarget;
import org.eclipse.swt.dnd.DropTargetAdapter;
import org.eclipse.swt.dnd.DropTargetEvent;
import org.eclipse.swt.dnd.TextTransfer;
import org.eclipse.swt.dnd.Transfer;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.List;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import sancho.core.Sancho;
import sancho.utility.SwissArmy;
import sancho.utility.TrustedSites;
import sancho.utility.UntrustedSiteException;
import sancho.view.MainWindow;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.transfer.UniformResourceLocator;
import sancho.view.utility.dialogs.CertificateDialog;
import sancho.view.utility.dialogs.DetailDialog;
import sancho.view.utility.dialogs.DialogIcon;

/** Finds in a web page, or in a folder of an FTP server, the links that can be downloaded. */
public class LinkRipper extends DetailDialog implements Runnable, IMenuListener {
   private static final Pattern FRAME_SITE = Pattern.compile("http://.+?suprnova.org");
   private static final Pattern FRAME = Pattern.compile("src='(.+?)'");
   private static final Pattern HAS_PATH = Pattern.compile("https?://.+/", Pattern.CASE_INSENSITIVE);
   MainWindow mainWindow;
   MenuManager popupMenu;
   boolean ripping;
   Thread thread;
   Label statusLabel;
   Button downloadSelectedButton;
   Button downloadAllButton;
   List urlList;
   Text urlText;
   String URLtoRip;
   private String errorText;

   public LinkRipper(Shell shell, MainWindow mainWindow) {
      super(shell, SResources.getString("dlg.ripper"), 640, true);
      this.mainWindow = mainWindow;
      this.setHeader(DialogIcon.LINK, SResources.getString("dlg.ripper.heading"), SResources.getString("dlg.ripper.info"));
      this.setShellStyle(SWT.SHELL_TRIM);
      this.rememberBounds("linkRipperWindowBounds");
   }

   private void activateDropTarget(Text text) {
      byte operations = 23;
      DropTarget dropTarget = new DropTarget(text, operations);
      final UniformResourceLocator urlTransfer = UniformResourceLocator.getInstance();
      TextTransfer textTransfer = TextTransfer.getInstance();
      dropTarget.setTransfer(new Transfer[]{urlTransfer, textTransfer});
      final Text linkEntryText = text;
      dropTarget.addDropListener(new DropTargetAdapter() {
         public void dragEnter(DropTargetEvent event) {
            // Request DROP_LINK only if the source offers it, else COPY, else NONE — forcing
            // detail=4 made SWT reject a COPY-only drag so the drop was never delivered.
            boolean supported = false;

            for (int i = 0; i < event.dataTypes.length; i++) {
               if (urlTransfer.isSupportedType(event.dataTypes[i])) {
                  supported = true;
                  break;
               }
            }

            if (supported && (event.operations & 4) != 0) {
               event.detail = 4;
            } else if ((event.operations & 1) != 0) {
               event.detail = 1;
            } else {
               event.detail = 0;
            }
         }

         public void drop(DropTargetEvent event) {
            if (event.data != null) {
               linkEntryText.append((String)event.data);
            }
         }
      });
   }

   public void addToClipBoard(String text) {
      MainWindow.copyToClipboard(text);
   }

   public boolean close() {
      this.mainWindow.closeLinkRipper();
      return super.close();
   }

   protected void createButtonsForButtonBar(Composite parent) {
      this.downloadSelectedButton = this.createActionButton(parent, IDialogConstants.OK_ID, "b.downloadSelected", this::downloadSelected);
      this.downloadAllButton = this.createActionButton(parent, IDialogConstants.CLIENT_ID, "b.downloadAll", this::downloadAll);
      super.createButtonsForButtonBar(parent);
      this.updateButtons();
   }

   private Button createActionButton(Composite parent, int id, String labelKey, Runnable action) {
      Button button = this.createButton(parent, id, SResources.getString(labelKey), false);
      button.addListener(SWT.Selection, event -> action.run());
      return button;
   }

   // The two buttons for downloading have their own listeners, and leave the window open.
   protected void okPressed() {
   }

   private void updateButtons() {
      this.downloadSelectedButton.setEnabled(this.urlList.getSelectionCount() > 0);
      this.downloadAllButton.setEnabled(this.urlList.getItemCount() > 0);
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      Composite row = this.createRow(composite, 3);
      this.createLabel(row, "rip.url");
      this.urlText = new Text(row, SWT.BORDER);
      if (PreferenceLoader.loadBoolean("dragAndDrop")) {
         this.activateDropTarget(this.urlText);
      }

      this.urlText.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      Button ripButton = new Button(row, SWT.PUSH);
      ripButton.setText(SResources.getString("rip.rip"));
      this.setButtonLayoutData(ripButton);
      ripButton.addListener(SWT.Selection, event -> this.ripLinks());
      this.urlText.addListener(SWT.FocusIn, event -> this.getShell().setDefaultButton(ripButton));
      this.urlText.addListener(SWT.FocusOut, event -> this.getShell().setDefaultButton(this.getButton(IDialogConstants.CANCEL_ID)));
      this.statusLabel = this.createTitle(composite, SResources.getString("rip.waiting"));
      this.urlList = new List(composite, SWT.BORDER | SWT.MULTI | SWT.H_SCROLL | SWT.V_SCROLL);
      GridData gridData = new GridData(SWT.FILL, SWT.FILL, true, true);
      gridData.widthHint = 100;
      gridData.heightHint = 12 * this.urlList.getItemHeight();
      this.urlList.setLayoutData(gridData);
      this.createMenu();
      this.urlList.addListener(SWT.Selection, event -> this.updateButtons());
      // The key Enter arrives here too.
      this.urlList.addListener(SWT.DefaultSelection, event -> {
         String[] selection = this.urlList.getSelection();
         if (selection.length == 1 && isFTP(selection[0]) && selection[0].endsWith("/")) {
            this.urlText.setText(selection[0]);
            this.ripLinks();
         } else {
            this.downloadSelected();
         }
      });
      return composite;
   }

   private static boolean isFTP(String url) {
      return url.toLowerCase(Locale.ROOT).startsWith("ftp");
   }

   private void createMenu() {
      this.popupMenu = new MenuManager("");
      this.popupMenu.setRemoveAllWhenShown(true);
      this.popupMenu.addMenuListener(this);
      this.urlList.setMenu(this.popupMenu.createContextMenu(this.urlList));
   }

   public void downloadAll() {
      for (int i = 0; i < this.urlList.getItems().length; i++) {
         SwissArmy.sendLink(Sancho.getCore(), this.urlList.getItems()[i]);
      }

      this.mainWindow.getStatusline().setText(SResources.getString("sl.linksSent") + this.urlList.getItemCount());
   }

   public void downloadSelected() {
      if (this.urlList.getSelectionCount() > 0) {
         String[] selection = this.urlList.getSelection();

         for (int i = 0; i < selection.length; i++) {
            SwissArmy.sendLink(Sancho.getCore(), selection[i]);
         }

         this.mainWindow.getStatusline().setText(SResources.getString("sl.linksSent") + selection.length);
      }
   }

   protected String getRawPage(String urlString) {
      try {
         InputStream input = TrustedSites.connect(urlString, CertificateDialog::ask).getInputStream();
         BufferedReader reader = new BufferedReader(new InputStreamReader(input));
         StringBuffer buffer = new StringBuffer();

         String line;
         while ((line = reader.readLine()) != null) {
            buffer.append(line);
         }

         reader.close();
         return buffer.toString();
      } catch (UntrustedSiteException untrustedSite) {
         this.errorText = untrustedSite.getExplanation();
         return null;
      } catch (IOException ioException) {
         Sancho.pDebug("LinkRipper: " + ioException);
         return null;
      }
   }

   public void menuAboutToShow(IMenuManager menuManager) {
      menuManager.add(new DownloadSelectedAction());
      menuManager.add(new DownloadAllAction());
      menuManager.add(new Separator());
      menuManager.add(new CopyAction());
      menuManager.add(new CopyAllAction());
      menuManager.add(new Separator());
      menuManager.add(new ToggleShowAllAction());
   }

   public void ripLinks() {
      String url = this.urlText.getText().trim();
      if (!this.ripping && !url.equals("")) {
         this.ripping = true;
         this.showLinks(new String[0]);
         this.statusLabel.setText(SResources.getString("rip.ripping"));
         this.URLtoRip = url;
         this.thread = new Thread(this);
         this.thread.setDaemon(true);
         this.thread.start();
      }
   }

   private void showLinks(String[] links) {
      this.urlList.setItems(links);
      this.statusLabel.setText(format("dlg.ripper.count", String.valueOf(links.length)));
      this.updateButtons();
   }

   public void run() {
      this.errorText = SResources.getString("rip.error");
      // Null if the page can't be read.
      String[] links = isFTP(this.URLtoRip) ? this.getFolderLinks() : this.getPageLinks();
      Display display = this.mainWindow.getShell().getDisplay();
      if (!display.isDisposed()) {
         display.asyncExec(() -> {
            this.ripping = false;
            if (!this.urlList.isDisposed()) {
               if (links == null) {
                  this.statusLabel.setText(escape(this.errorText));
               } else {
                  this.showLinks(links);
               }
            }
         });
      }
   }

   private String[] getPageLinks() {
      if (!this.URLtoRip.toLowerCase(Locale.ROOT).startsWith("http")) {
         this.URLtoRip = "http://" + this.URLtoRip;
      }

      if (!HAS_PATH.matcher(this.URLtoRip).find()) {
         this.URLtoRip = this.URLtoRip + "/";
      }

      String rawPage = this.getRawPage(this.URLtoRip);
      if (rawPage != null && FRAME_SITE.matcher(this.URLtoRip).find()) {
         Matcher frameMatcher = FRAME.matcher(rawPage);
         if (frameMatcher.find()) {
            rawPage = this.getRawPage(frameMatcher.group(1) + "list_news.html");
         }
      }

      return rawPage == null ? null : SwissArmy.parseLinks(rawPage);
   }

   private String[] getFolderLinks() {
      if (!this.URLtoRip.endsWith("/")) {
         this.URLtoRip = this.URLtoRip + "/";
      }

      ArrayList<String> links = new ArrayList<>();

      try (BufferedReader reader = new BufferedReader(new InputStreamReader(new URL(this.URLtoRip).openStream()))) {
         String line;
         while ((line = reader.readLine()) != null) {
            // The name of the file is after eight columns, and can have spaces.
            String[] columns = line.trim().split("\\s+", 9);
            if (columns.length > 8) {
               links.add(this.URLtoRip + columns[8] + (line.startsWith("d") ? "/" : ""));
            }
         }
      } catch (IOException ioException) {
         Sancho.pDebug("LinkRipper: " + ioException);
         return null;
      }

      return links.toArray(new String[0]);
   }

   public void setCurrentLinks(String[] rawLinks) {
      this.showLinks(rawLinks == null ? new String[0] : SwissArmy.parseLinks(rawLinks));
   }

   public void setFocus() {
      this.getShell().setFocus();
   }

   public void setInputURL(String url) {
      if (url != null) {
         this.urlText.setText(url);
      }
   }

   // Context-menu action: copy the selected links to the clipboard.
   private class CopyAction extends Action {
      public CopyAction() {
         super(SResources.getString("mi.copy"));
         this.setImageDescriptor(SResources.getImageDescriptor("copy"));
      }

      public void run() {
         String text = "";

         for (int i = 0; i < urlList.getSelection().length; i++) {
            text = text + urlList.getSelection()[i] + "\n";
         }

         if (!text.equals("")) {
            addToClipBoard(text);
         }
      }
   }

   // Context-menu action: copy every ripped link to the clipboard.
   private class CopyAllAction extends Action {
      public CopyAllAction() {
         super(SResources.getString("mi.copyAll"));
         this.setImageDescriptor(SResources.getImageDescriptor("plus"));
      }

      public void run() {
         String text = "";

         for (int i = 0; i < urlList.getItems().length; i++) {
            text = text + urlList.getItems()[i] + "\n";
         }

         if (!text.equals("")) {
            addToClipBoard(text);
         }
      }
   }

   // Context-menu action: send every ripped link to the core for download.
   private class DownloadAllAction extends Action {
      public DownloadAllAction() {
         super(SResources.getString("mi.downloadAll"));
         this.setImageDescriptor(SResources.getImageDescriptor("down_arrow_green"));
      }

      public void run() {
         downloadAll();
      }
   }

   // Context-menu action: send the selected links to the core for download.
   private class DownloadSelectedAction extends Action {
      public DownloadSelectedAction() {
         super(SResources.getString("mi.downloadSelected"));
         this.setImageDescriptor(SResources.getImageDescriptor("down_arrow_yellow"));
      }

      public void run() {
         downloadSelected();
      }
   }

   // Context-menu toggle: persist the "show all links" preference (no outer state needed).
   private static class ToggleShowAllAction extends Action {
      public ToggleShowAllAction() {
         super(SResources.getString("mi.showAll"), 2);
      }

      public boolean isChecked() {
         return PreferenceLoader.loadBoolean("linkRipperShowAll");
      }

      public void run() {
         PreferenceLoader.getPreferenceStore().setValue("linkRipperShowAll", !this.isChecked());
      }
   }
}

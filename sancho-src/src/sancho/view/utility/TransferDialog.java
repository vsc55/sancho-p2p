package sancho.view.utility;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.ProgressBar;
import org.eclipse.swt.widgets.Shell;
import sancho.core.CoreFactory;
import sancho.core.Sancho;
import sancho.model.mldonkey.IPreview;
import sancho.utility.SwissArmy;
import sancho.view.utility.dialogs.DetailDialog;
import sancho.view.utility.dialogs.DialogIcon;

/** Brings a file from the core to a folder of this computer, and closes when it ends. */
public class TransferDialog extends DetailDialog {
   private static final int STEPS = 1000;
   private static final int UPDATE_INTERVAL = 1000;
   private volatile boolean cancel;
   private final String downloadDirectory;
   private final IPreview iPreview;
   private int[] subFileNums;
   private ProgressBar progressBar;
   private Label statusLabel;
   private Label percentLabel;

   public TransferDialog(Shell shell, IPreview iPreview, int[] subFileNums, String downloadDirectory) {
      super(new Shell(shell.getDisplay()), SResources.getString("dlg.transfer"), 520, false);
      this.iPreview = iPreview;
      this.subFileNums = subFileNums;
      this.downloadDirectory = downloadDirectory;
      if (subFileNums.length == 1 && subFileNums[0] == -1) {
         String[] subFileNames = iPreview.getSubFileNames();
         if (subFileNames != null) {
            this.subFileNums = new int[subFileNames.length];

            for (int i = 0; i < subFileNames.length; i++) {
               this.subFileNums[i] = i;
            }
         }
      }

      this.setHeader(DialogIcon.DOWNLOAD, iPreview.getName(), format("dlg.transfer.folder", downloadDirectory));
      this.setShellStyle(SWT.TITLE | SWT.CLOSE | SWT.MIN);
      this.setBlockOnOpen(false);
      this.rememberBounds("transferDialogWindowBounds");
   }

   // The transfer starts with the window open, because it writes in it.
   public int open() {
      int result = super.open();
      Thread thread = new Thread(this::transferAll);
      thread.setDaemon(true);
      thread.start();
      return result;
   }

   // The thread sees that it is cancelled after the piece of file that it is reading. There is no need to wait for it.
   public boolean close() {
      this.cancel = true;
      Composite parent = this.getShell().getParent();
      boolean closed = super.close();
      if (parent != null) {
         parent.dispose();
      }

      return closed;
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      this.progressBar = new ProgressBar(composite, SWT.HORIZONTAL | SWT.SMOOTH);
      this.progressBar.setMaximum(STEPS);
      this.progressBar.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      Composite row = this.createRow(composite, 2);
      this.statusLabel = this.createWrappedLabel(row, SResources.getString("dlg.transfer.connecting"), 50, 1);
      // An error can take two lines.
      ((GridData)this.statusLabel.getLayoutData()).heightHint = this.convertHeightInCharsToPixels(2);
      this.percentLabel = new Label(row, SWT.END);
      GridData gridData = new GridData(SWT.END, SWT.BEGINNING, false, false);
      gridData.widthHint = this.convertWidthInCharsToPixels(8);
      this.percentLabel.setLayoutData(gridData);
      return composite;
   }

   protected void createButtonsForButtonBar(Composite parent) {
      this.createButton(parent, IDialogConstants.CANCEL_ID, SResources.getString("b.cancel"), false);
   }

   private void update(Runnable change) {
      Shell shell = this.getShell();
      if (shell != null && !shell.isDisposed()) {
         shell.getDisplay().asyncExec(() -> {
            if (!shell.isDisposed()) {
               change.run();
            }
         });
      }
   }

   private void showProgress(long bytes, long total, long rate) {
      this.update(() -> {
         String text = format("dlg.transfer.progress", SwissArmy.calcStringSize(bytes), total > 0 ? SwissArmy.calcStringSize(total) : "?");
         this.statusLabel.setText(text + " (" + SwissArmy.calcStringSize(rate) + "/s)");
         if (total > 0) {
            this.progressBar.setSelection((int)(bytes * STEPS / total));
            this.percentLabel.setText(bytes * 100 / total + " %");
         }
      });
   }

   private void showError(String text) {
      this.update(() -> {
         this.progressBar.setState(SWT.ERROR);
         this.percentLabel.setText("");
         this.statusLabel.setForeground(Tone.DANGER.getColor(this.statusLabel.getBackground()));
         this.statusLabel.setText(escape(text));
         this.getButton(IDialogConstants.CANCEL_ID).setText(SResources.getString("b.close"));
      });
   }

   private void transferAll() {
      if (!new File(this.downloadDirectory).isDirectory()) {
         this.showError(SResources.getString("dlg.folder.notFound"));
      } else {
         try {
            for (int subFileNum : this.subFileNums) {
               if (this.cancel || !this.transfer(subFileNum)) {
                  return;
               }
            }

            this.update(this::close);
         } catch (IOException ioException) {
            Sancho.pDebug("TransferDialog: " + ioException);
            this.showError(format("dlg.transfer.error", String.valueOf(ioException.getMessage())));
         }
      }
   }

   // The number is -1 for the whole file.
   private String getFileName(int subFileNum) {
      String[] subFileNames = subFileNum == -1 ? null : this.iPreview.getSubFileNames();
      return subFileNames != null && subFileNum < subFileNames.length ? subFileNames[subFileNum] : this.iPreview.getName();
   }

   // The name comes from the core, and in a torrent from whoever made it: it must not lead out of the folder.
   private static String getSafeName(String name) {
      boolean windows = File.separatorChar == '\\';
      StringBuilder safeName = new StringBuilder();

      for (String part : name.split(windows ? "[/\\\\]" : "/")) {
         if (windows) {
            // Windows ignores the spaces and points of the end, so ".. " is "..".
            part = part.replaceAll("[<>:\"|?*\\p{Cntrl}]", "_").replaceAll("[ .]+$", "");
            // A device, with any extension: what is written in it is lost.
            if (part.matches("(?i)(con|prn|aux|nul|com\\d|lpt\\d) *(\\..*)?")) {
               part = "_" + part;
            }
         }

         if (!part.isEmpty() && !part.equals(".") && !part.equals("..")) {
            safeName.append(safeName.length() == 0 ? "" : "/").append(part);
         }
      }

      return safeName.length() == 0 ? "file" : safeName.toString();
   }

   private File createTarget(int subFileNum) {
      String name = getSafeName(this.getFileName(subFileNum));
      File target = new File(this.downloadDirectory, name);
      if (name.indexOf("/") != -1) {
         target.getParentFile().mkdirs();
      }

      for (int suffix = 1; target.exists(); suffix++) {
         target = new File(this.downloadDirectory, name + "." + suffix);
      }

      return target;
   }

   private boolean transfer(int subFileNum) throws IOException {
      HttpURLConnection connection = (HttpURLConnection)new URL(this.iPreview.getPreviewURL()).openConnection();
      CoreFactory coreFactory = Sancho.getCoreFactory();
      if (!coreFactory.getPassword().equals("")) {
         String credentials = coreFactory.getUsername() + ":" + coreFactory.getPassword();
         connection.setRequestProperty("Authorization", "Basic " + Base64.encode(credentials.getBytes()));
      }

      if (subFileNum != -1) {
         connection.setRequestProperty("Range", this.iPreview.getContentRange(subFileNum));
      }

      int responseCode = connection.getResponseCode();
      if (responseCode != HttpURLConnection.HTTP_OK && responseCode != HttpURLConnection.HTTP_PARTIAL) {
         // Without the address, which has the password.
         this.showError(format("dlg.transfer.answer", responseCode + " " + connection.getResponseMessage()));
         return false;
      }

      File target = this.createTarget(subFileNum);
      this.update(() -> this.setHeading(target.getName()));
      long total = connection.getContentLengthLong();

      try (InputStream input = connection.getInputStream(); OutputStream output = new BufferedOutputStream(new FileOutputStream(target))) {
         byte[] buffer = new byte[131072];
         long bytes = 0L;
         long startTime = System.currentTimeMillis();
         long lastUpdateTime = 0L;
         int count;

         while (!this.cancel && (count = input.read(buffer)) != -1) {
            output.write(buffer, 0, count);
            bytes += count;
            long now = System.currentTimeMillis();
            if (now > lastUpdateTime + UPDATE_INTERVAL) {
               lastUpdateTime = now;
               this.showProgress(bytes, total, bytes * 1000L / Math.max(1000L, now - startTime));
            }
         }
      }

      return true;
   }
}

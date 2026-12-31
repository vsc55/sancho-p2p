package sancho.view.transfer;

import java.util.List;
import org.eclipse.swt.widgets.Shell;
import sancho.model.mldonkey.File;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.HeaderDialog;
import sancho.view.utility.dialogs.QuestionDialog;

/** Asks before it cancels downloads, because the core deletes what it has of them. */
public final class CancelDownloadsDialog {
   private CancelDownloadsDialog() {
   }

   public static boolean ask(Shell shell, List<File> files) {
      String consequence = SResources.getString("dlg.cancelDownload.text");
      if (files.size() == 1) {
         return create(shell, SResources.getString("dlg.cancelDownload.question"), files.get(0).getName(), SResources.getString("dlg.cancelDownload.accept"))
            .withText(consequence)
            .ask();
      }

      String count = String.valueOf(files.size());
      return create(shell, HeaderDialog.format("dlg.cancelDownloads.question", count), consequence, HeaderDialog.format("dlg.cancelDownloads.accept", count))
         .withNames(files.stream().map(File::getName).toList())
         .ask();
   }

   private static QuestionDialog create(Shell shell, String question, String subheading, String acceptText) {
      return new QuestionDialog(shell, HeaderDialog.Tone.DANGER, DialogIcon.DELETE, question, subheading, acceptText);
   }
}

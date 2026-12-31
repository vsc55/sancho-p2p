package sancho.view.search.result;

import java.util.Arrays;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.List;
import org.eclipse.swt.widgets.Shell;
import sancho.model.mldonkey.Result;
import sancho.model.mldonkey.enums.EnumNetwork;
import sancho.model.mldonkey.enums.EnumType;
import sancho.model.mldonkey.utility.Tag;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DetailDialog;
import sancho.view.utility.dialogs.DialogIcon;

/** The details of a search result. It returns OK to download it. */
public class ResultDetailDialog extends DetailDialog {
   private final Result result;

   public ResultDetailDialog(Shell shell, Result result) {
      super(shell, SResources.getString("s.r.resultDetails"), 620, false);
      this.result = result;
      String key = result.downloaded() ? "dlg.result.downloaded" : "dlg.network";
      this.setHeader(DialogIcon.SEARCH, result.getName(), format(key, result.getEnumNetwork().getName()));
   }

   protected void createButtonsForButtonBar(Composite parent) {
      this.createButton(parent, IDialogConstants.OK_ID, SResources.getString("b.download"), true);
      this.createButton(parent, IDialogConstants.CANCEL_ID, SResources.getString("b.close"), false);
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      Composite facts = createFacts(composite, 3);
      this.addFact(facts, getLabelText("dd.f.size"), this.result.getSizeString());
      this.addFact(facts, getLabelText("dd.f.availability"), String.valueOf(this.result.getAvail()));
      this.addFact(facts, getLabelText("dd.c.kind"), this.result.getType());
      if (!this.result.getFormat().isEmpty()) {
         this.addFact(facts, getLabelText("r.tt.format"), this.result.getFormat());
      }

      for (Tag tag : this.result.getTagList()) {
         if (!tag.getName().equalsIgnoreCase("availability")) {
            String value = tag.getType() == EnumType.STRING ? tag.getStringValue() : String.valueOf(tag.getValue());
            this.addFact(facts, capitalize(this.result.localizeTagName(tag.getName())), value);
         }
      }

      this.createNames(composite);
      this.createHashes(composite);
      return composite;
   }

   private void addFact(Composite facts, String name, String value) {
      setFact(this.createFact(facts, name, 1), value);
   }

   private static String capitalize(String text) {
      return text.isEmpty() ? text : text.substring(0, 1).toUpperCase() + text.substring(1);
   }

   // The first name is in the header.
   private void createNames(Composite composite) {
      String[] names = this.result.getNames();
      if (names.length > 1) {
         String[] otherNames = Arrays.copyOfRange(names, 1, names.length);
         Arrays.sort(otherNames, String.CASE_INSENSITIVE_ORDER);
         this.createTitle(composite, SResources.getString("dlg.result.otherNames"));
         List nameList = new List(createTableArea(composite, 90), SWT.BORDER | SWT.H_SCROLL | SWT.V_SCROLL);
         nameList.setItems(otherNames);
      }
   }

   private void createHashes(Composite composite) {
      String[] hashes = this.result.getUIDs();
      if (hashes == null && this.result.getEnumNetwork() == EnumNetwork.DONKEY) {
         hashes = new String[]{this.result.getMD4().toUpperCase()};
      }

      if (hashes != null && hashes.length > 0) {
         Composite panel = this.createPanel(composite, DialogIcon.FILE, SResources.getString("l.file"));

         for (String hash : hashes) {
            setFact(this.createFact(panel, getLabelText("dd.f.hash"), 2), hash);
         }
      }
   }
}

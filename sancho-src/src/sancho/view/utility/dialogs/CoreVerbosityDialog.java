package sancho.view.utility.dialogs;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;
import sancho.core.Sancho;
import sancho.model.mldonkey.Option;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;

/** What the core writes in its log: the words of its "verbosity" option. */
public class CoreVerbosityDialog extends HeaderDialog {
   private static final int COLUMNS = 3;
   private static final String ALL = "all";
   private static final List<String> KEYWORDS = List.of(
      "act", "bw", "connect", "do", "file", "hc", "hid", "hs", "loc", "mc", "mct", "md4", "mr", "ms", "net", "ov", "redir", "share", "sm",
      "super", "swarming", "tor", "udp", "unexp", "unk", "up", "verb"
   );
   private final Map<String, Button> checks = new LinkedHashMap<>();
   // The ones that Sancho does not know are kept.
   private final Set<String> otherKeywords = new LinkedHashSet<>();

   public CoreVerbosityDialog(Shell shell) {
      super(shell, SResources.getString("menu.tools.coreVerbosity"));
      this.setHeader(DialogIcon.LIST, SResources.getString("dlg.verbosity.heading"), SResources.getString("dlg.verbosity.info"));
   }

   private static Option getOption() {
      return Sancho.hasCollectionFactory() ? (Option)Sancho.getCore().getOptionCollection().get("verbosity") : null;
   }

   protected String getAcceptText() {
      return SResources.getString("b.save");
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      composite.setLayout(WidgetFactory.createGridLayout(COLUMNS, MARGIN, 14, 16, 6, false));
      this.createCheck(composite, ALL).setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, COLUMNS, 1));
      createLine(composite, COLUMNS);
      KEYWORDS.forEach(keyword -> this.createCheck(composite, keyword));
      Option option = getOption();
      if (option != null) {
         this.select(option.getValue());
      }

      return composite;
   }

   private Button createCheck(Composite composite, String keyword) {
      Button button = new Button(composite, SWT.CHECK);
      button.setText(SResources.getString("cv." + keyword) + " (" + keyword + ")");
      button.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      this.checks.put(keyword, button);
      return button;
   }

   private void select(String value) {
      for (String word : value.trim().toLowerCase(Locale.ROOT).split("\\s+")) {
         // Two of them have another name too.
         String keyword = word.equals("raw") ? "mr" : word.equals("ultra") ? "super" : word;
         if (this.checks.containsKey(keyword)) {
            this.checks.get(keyword).setSelection(true);
         } else if (!keyword.isEmpty()) {
            this.otherKeywords.add(keyword);
         }
      }
   }

   protected void createButtonBarStart(Composite row) {
      this.createStartButton(row, "b.deselectAll", () -> this.checks.values().forEach(button -> button.setSelection(false)));
   }

   protected void okPressed() {
      Option option = getOption();
      if (option != null) {
         List<String> words = new ArrayList<>();
         this.checks.forEach((keyword, button) -> {
            if (button.getSelection()) {
               words.add(keyword);
            }
         });
         words.addAll(this.otherKeywords);
         option.setValue(String.join(" ", words));
      }

      super.okPressed();
   }
}

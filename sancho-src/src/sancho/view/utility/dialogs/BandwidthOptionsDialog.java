package sancho.view.utility.dialogs;

import java.util.Arrays;
import java.util.stream.Stream;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.List;
import org.eclipse.swt.widgets.Shell;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;

/** Chooses which options of the core are in the bandwidth window. */
class BandwidthOptionsDialog extends HeaderDialog {
   private final String[] allOptions;
   private String[] chosenOptions;
   private List allList;
   private List chosenList;

   BandwidthOptionsDialog(Shell shell, String[] allOptions, String[] chosenOptions) {
      super(shell, SResources.getString("dlg.bandwidthOptions"));
      this.allOptions = allOptions;
      this.chosenOptions = chosenOptions;
      this.setHeader(DialogIcon.LIST, SResources.getString("dlg.bandwidthOptions"), SResources.getString("dlg.bandwidthOptions.info"));
   }

   String[] getChosenOptions() {
      return this.chosenOptions;
   }

   protected String getAcceptText() {
      return SResources.getString("b.save");
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      composite.setLayout(WidgetFactory.createGridLayout(3, MARGIN, 14, 10, 6, false));
      this.createLabel(composite, "dlg.bandwidthOptions.all");
      this.createLabel(composite, "").setText("");
      this.createLabel(composite, "dlg.bandwidthOptions.chosen");
      this.allList = this.createList(composite);
      Composite buttons = new Composite(composite, SWT.NONE);
      buttons.setLayout(WidgetFactory.createGridLayout(1, 0, 0, 0, 8, false));
      Button addButton = this.createListButton(buttons, "b.add", this.allList, this::add);
      this.chosenList = this.createList(composite);
      Button removeButton = this.createListButton(buttons, "b.remove", this.chosenList, this::remove);
      this.chosenList.setItems(this.chosenOptions);
      this.updateAllList();
      addButton.setEnabled(false);
      removeButton.setEnabled(false);
      return composite;
   }

   private List createList(Composite composite) {
      List list = new List(composite, SWT.BORDER | SWT.MULTI | SWT.V_SCROLL | SWT.H_SCROLL);
      GridData gridData = new GridData(SWT.FILL, SWT.FILL, true, true);
      gridData.widthHint = this.convertWidthInCharsToPixels(38);
      gridData.heightHint = 12 * list.getItemHeight();
      list.setLayoutData(gridData);
      return list;
   }

   private Button createListButton(Composite buttons, String labelKey, List list, Runnable action) {
      Button button = new Button(buttons, SWT.PUSH);
      button.setText(SResources.getString(labelKey));
      button.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      Runnable run = () -> {
         action.run();
         button.setEnabled(false);
         this.getButton(IDialogConstants.OK_ID).setEnabled(this.chosenList.getItemCount() > 0);
      };
      button.addListener(SWT.Selection, event -> run.run());
      list.addListener(SWT.Selection, event -> button.setEnabled(list.getSelectionCount() > 0));
      list.addListener(SWT.DefaultSelection, event -> run.run());
      return button;
   }

   private void add() {
      for (String option : this.allList.getSelection()) {
         this.chosenList.add(option);
      }

      this.updateAllList();
   }

   private void remove() {
      this.chosenList.remove(this.chosenList.getSelectionIndices());
      this.updateAllList();
   }

   // An option is in only one of the lists.
   private void updateAllList() {
      java.util.List<String> chosen = Arrays.asList(this.chosenList.getItems());
      this.allList.setItems(Stream.of(this.allOptions).filter(option -> !chosen.contains(option)).sorted().toArray(String[]::new));
   }

   protected void okPressed() {
      this.chosenOptions = this.chosenList.getItems();
      super.okPressed();
   }
}

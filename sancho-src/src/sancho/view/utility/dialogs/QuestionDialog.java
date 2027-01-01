package sancho.view.utility.dialogs;

import java.util.ArrayList;
import java.util.List;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.jface.layout.TableColumnLayout;
import org.eclipse.jface.viewers.ColumnWeightData;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;
import sancho.view.utility.SResources;

/**
 * Asks what to do. The question is in the header, and it can have an explanation, a list of names, a table to choose one
 * of its rows and a check. The buttons say what they do. It can have one more answer, OTHER, between the usual ones.
 */
public class QuestionDialog extends HeaderDialog {
   public static final int OTHER = IDialogConstants.CLIENT_ID + 1;
   private static final int TEXT_WIDTH = 62;
   private static final int VISIBLE_NAMES = 8;
   private final String acceptText;
   private final List<String> names = new ArrayList<>();
   private final List<String> columnKeys = new ArrayList<>();
   private final List<List<String>> rows = new ArrayList<>();
   private int selectedRow;
   private String text = "";
   private String checkKey;
   private boolean checked;
   private String otherKey;
   private String cancelKey = "b.goBack";

   public QuestionDialog(Shell shell, Tone tone, DialogIcon icon, String heading, String subheading, String acceptText) {
      super(shell, "Sancho");
      this.acceptText = acceptText;
      this.setTone(tone);
      this.setHeader(icon, heading, subheading);
   }

   public QuestionDialog withText(String explanation) {
      this.text = explanation == null ? "" : explanation.trim();
      return this;
   }

   public QuestionDialog withNames(List<String> shownNames) {
      this.names.addAll(shownNames);
      return this;
   }

   // The first row is selected.
   public QuestionDialog withRows(List<String> shownColumnKeys, List<List<String>> shownRows) {
      this.columnKeys.addAll(shownColumnKeys);
      this.rows.addAll(shownRows);
      return this;
   }

   public QuestionDialog withCheck(String labelKey) {
      this.checkKey = labelKey;
      return this;
   }

   public QuestionDialog withOther(String labelKey) {
      this.otherKey = labelKey;
      return this;
   }

   // Null for a window with nothing to refuse.
   public QuestionDialog withCancel(String labelKey) {
      this.cancelKey = labelKey;
      return this;
   }

   // The other windows can be used while this one is open.
   public QuestionDialog withoutModality() {
      this.setShellStyle(this.getShellStyle() & ~SWT.APPLICATION_MODAL);
      return this;
   }

   public boolean ask() {
      return this.open() == OK;
   }

   public boolean isChecked() {
      return this.checked;
   }

   public int getSelectedRow() {
      return this.selectedRow;
   }

   protected String getAcceptText() {
      return this.acceptText;
   }

   protected Control createDialogArea(Composite parent) {
      if (this.text.isEmpty() && this.names.isEmpty() && this.rows.isEmpty() && this.checkKey == null) {
         this.createHeader(parent);
         return parent;
      }

      Composite composite = (Composite)super.createDialogArea(parent);
      if (!this.text.isEmpty()) {
         this.createWrappedLabel(composite, this.text, TEXT_WIDTH, 2);
      }

      if (!this.names.isEmpty()) {
         org.eclipse.swt.widgets.List list = new org.eclipse.swt.widgets.List(composite, SWT.BORDER | SWT.V_SCROLL | SWT.H_SCROLL);
         list.setItems(this.names.toArray(new String[0]));
         GridData gridData = new GridData(SWT.FILL, SWT.FILL, true, true, 2, 1);
         gridData.widthHint = this.convertWidthInCharsToPixels(TEXT_WIDTH);
         gridData.heightHint = Math.min(VISIBLE_NAMES, this.names.size()) * list.getItemHeight();
         list.setLayoutData(gridData);
      }

      if (!this.rows.isEmpty()) {
         this.createTable(composite);
      }

      if (this.checkKey != null) {
         Button check = new Button(composite, SWT.CHECK);
         check.setText(SResources.getString(this.checkKey));
         check.setLayoutData(new GridData(SWT.BEGINNING, SWT.CENTER, false, false, 2, 1));
         check.addListener(SWT.Selection, event -> this.checked = check.getSelection());
      }

      return composite;
   }

   private void createTable(Composite composite) {
      Composite area = new Composite(composite, SWT.NONE);
      TableColumnLayout layout = new TableColumnLayout();
      area.setLayout(layout);
      Table table = new Table(area, SWT.BORDER | SWT.SINGLE | SWT.FULL_SELECTION | SWT.V_SCROLL);
      table.setHeaderVisible(true);

      for (String columnKey : this.columnKeys) {
         new TableColumn(table, SWT.LEFT).setText(SResources.getString(columnKey));
      }

      for (List<String> row : this.rows) {
         new TableItem(table, SWT.NONE).setText(row.toArray(new String[0]));
      }

      // Each column has the space that its texts need, and its part of what is left.
      int width = 2 * table.getBorderWidth();

      for (TableColumn column : table.getColumns()) {
         column.pack();
         layout.setColumnData(column, new ColumnWeightData(column.getWidth(), column.getWidth()));
         width += column.getWidth();
      }

      if (this.rows.size() > VISIBLE_NAMES) {
         width += table.getVerticalBar().getSize().x;
      }

      table.setSelection(this.selectedRow);
      table.addListener(SWT.Selection, event -> {
         // A click below the rows selects none.
         if (table.getSelectionIndex() == -1) {
            table.setSelection(this.selectedRow);
         } else {
            this.selectedRow = table.getSelectionIndex();
         }
      });
      table.addListener(SWT.DefaultSelection, event -> this.okPressed());
      GridData gridData = new GridData(SWT.FILL, SWT.FILL, true, true, 2, 1);
      gridData.widthHint = Math.max(width, this.convertWidthInCharsToPixels(TEXT_WIDTH));
      gridData.heightHint = table.getHeaderHeight() + Math.min(VISIBLE_NAMES, this.rows.size()) * table.getItemHeight() + 2 * table.getBorderWidth();
      area.setLayoutData(gridData);
   }

   protected void createButtonsForButtonBar(Composite parent) {
      boolean danger = this.getTone() == Tone.DANGER;
      this.createButton(parent, IDialogConstants.OK_ID, escape(this.getAcceptText()), !danger);
      if (this.otherKey != null) {
         this.createButton(parent, OTHER, SResources.getString(this.otherKey), false);
      }

      if (this.cancelKey != null) {
         this.createButton(parent, IDialogConstants.CANCEL_ID, SResources.getString(this.cancelKey), danger);
      }
   }

   protected void buttonPressed(int buttonId) {
      if (buttonId == OTHER) {
         this.setReturnCode(OTHER);
         this.close();
      } else {
         super.buttonPressed(buttonId);
      }
   }
}

package sancho.view.status;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.layout.RowData;
import org.eclipse.swt.layout.RowLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import sancho.model.mldonkey.CoreInfo;
import sancho.model.mldonkey.Network;
import sancho.utility.SwissArmy;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.HeaderDialog;
import sancho.view.utility.dialogs.UnderlineTabRenderer;

/** The lower part of the Status tab: networks, disks, ports and notices. */
public class StatusPages {
   // The disks change slowly, and the core stops while it looks at them.
   private static final long VOLUMES_AGE = 5 * 60 * 1000L;
   private final CTabFolder tabFolder;
   private final CTabItem networksPage;
   private final CTabItem volumesPage;
   private final CTabItem portsPage;
   private final CTabItem noticesPage;
   private final ActiveNetworksTable networksTable;
   private final VolumesTable volumesTable;
   private final PortsTable portsTable;
   private final NoticesTable noticesTable;
   private final NoticeHistory noticeHistory;
   private final Composite buttonRow;
   private final Label timeLabel;
   private final Button refreshButton;
   private final Button clearButton;
   private CoreInfo coreInfo;

   public StatusPages(Composite parent, NoticeHistory noticeHistory) {
      this.noticeHistory = noticeHistory;
      this.tabFolder = UnderlineTabRenderer.createTabFolder(parent, parent.getBackground());
      this.networksPage = this.createPage(DialogIcon.GLOBE, "status.networks");
      this.networksTable = new ActiveNetworksTable((Composite)this.networksPage.getControl());
      this.volumesPage = this.createPage(DialogIcon.DISC, "status.volumes");
      this.volumesTable = new VolumesTable((Composite)this.volumesPage.getControl());
      this.portsPage = this.createPage(DialogIcon.PLUG, "status.ports");
      this.portsTable = new PortsTable((Composite)this.portsPage.getControl());
      this.noticesPage = this.createPage(DialogIcon.INFO, "status.notices");
      this.noticesTable = new NoticesTable((Composite)this.noticesPage.getControl());
      this.buttonRow = new Composite(this.tabFolder, SWT.NONE);
      RowLayout rowLayout = new RowLayout();
      rowLayout.marginLeft = 0;
      rowLayout.marginRight = 0;
      rowLayout.spacing = 10;
      rowLayout.center = true;
      this.buttonRow.setLayout(rowLayout);
      this.timeLabel = new Label(this.buttonRow, SWT.RIGHT);
      this.timeLabel.setForeground(HeaderDialog.mix(parent.getForeground(), parent.getBackground(), 70));
      this.timeLabel.setLayoutData(new RowData());
      this.refreshButton = this.createButton("status.update", "rotate", this::askAgain);
      this.clearButton = this.createButton("mi.clear", "clear", noticeHistory::clear);
      this.tabFolder.setTopRight(this.buttonRow, SWT.RIGHT);
      this.tabFolder.addListener(SWT.Selection, event -> {
         this.ask();
         this.refreshButtons();
      });
      this.tabFolder.setSelection(0);
      this.refreshNotices();
      this.refreshButtons();
      noticeHistory.setOnChange(this::refreshNotices);
      this.tabFolder.addListener(SWT.Dispose, event -> noticeHistory.setOnChange(() -> {}));
   }

   private CTabItem createPage(DialogIcon icon, String textKey) {
      CTabItem item = new CTabItem(this.tabFolder, SWT.NONE);
      item.setText(HeaderDialog.escape(SResources.getString(textKey)));
      UnderlineTabRenderer.setIcon(item, icon);
      Composite page = new Composite(this.tabFolder, SWT.NONE);
      GridLayout gridLayout = WidgetFactory.createGridLayout(1, 0, 0, 0, 0, false);
      gridLayout.marginTop = 10;
      page.setLayout(gridLayout);
      item.setControl(page);
      return item;
   }

   private Button createButton(String textKey, String image, Runnable action) {
      Button button = new Button(this.buttonRow, SWT.PUSH);
      button.setText(HeaderDialog.escape(SResources.getString(textKey)));
      button.setImage(SResources.getImage(image));
      button.setLayoutData(new RowData());
      button.addListener(SWT.Selection, event -> action.run());
      return button;
   }

   // Null if there is no connection.
   public void setCoreInfo(CoreInfo coreInfo) {
      this.coreInfo = coreInfo;
   }

   // Opens the page of the notices.
   public void showNotices() {
      this.tabFolder.setSelection(this.noticesPage);
      this.refreshButtons();
   }

   public void setFocus() {
      this.tabFolder.getSelection().getControl().setFocus();
   }

   // Only what is seen, and not if it is known already.
   public void ask() {
      if (this.coreInfo != null) {
         this.coreInfo.getVolumes().askIfOlderThan(VOLUMES_AGE);
         if (this.tabFolder.getSelection() == this.portsPage) {
            this.coreInfo.getPorts().askIfOlderThan(Long.MAX_VALUE);
         }
      }
   }

   private void askAgain() {
      CoreInfo.Question<?> question = this.getQuestion();
      if (question != null) {
         question.ask();
         this.refreshButtons();
      }
   }

   // The one of the selected page.
   private CoreInfo.Question<?> getQuestion() {
      if (this.coreInfo == null) {
         return null;
      }

      CTabItem page = this.tabFolder.getSelection();
      return page == this.volumesPage ? this.coreInfo.getVolumes() : page == this.portsPage ? this.coreInfo.getPorts() : null;
   }

   public void refresh(Network[] networks, boolean lowVolume) {
      this.networksTable.refresh(networks);
      this.volumesTable.refresh(this.coreInfo == null ? null : this.coreInfo.getVolumes().getAnswer());
      this.portsTable.refresh(this.coreInfo == null ? null : this.coreInfo.getPorts().getAnswer(), networks);
      this.volumesPage.setImage(lowVolume ? SResources.getImage("warning") : null);
      this.refreshButtons();
   }

   private void refreshNotices() {
      int count = this.noticeHistory.getEntries().size();
      this.noticesTable.refresh(this.noticeHistory.getEntries());
      this.noticesPage.setText(HeaderDialog.escape(SResources.getString("status.notices")) + (count > 0 ? " (" + count + ")" : ""));
      this.clearButton.setEnabled(count > 0);
   }

   private void refreshButtons() {
      CTabItem page = this.tabFolder.getSelection();
      boolean asked = page == this.volumesPage || page == this.portsPage;
      CoreInfo.Question<?> question = this.getQuestion();
      this.refreshButton.setEnabled(question != null && !question.isWaiting());
      String time = question == null ? "" : getTimeText(question);
      boolean changed = setShown(this.refreshButton, asked) | setShown(this.clearButton, page == this.noticesPage) | setShown(this.timeLabel, !time.isEmpty());
      if (!this.timeLabel.getText().equals(time)) {
         this.timeLabel.setText(time);
         changed = true;
      }

      if (changed) {
         this.tabFolder.setTopRight(null);
         this.tabFolder.setTopRight(this.buttonRow, SWT.RIGHT);
         this.buttonRow.layout(true);
      }
   }

   private static String getTimeText(CoreInfo.Question<?> question) {
      if (question.isWaiting()) {
         return SResources.getString("status.details.waiting");
      } else if (question.getAnswerTime() == 0) {
         return "";
      } else if (question.getAnswer() == null) {
         return SResources.getString("status.notKnown");
      }

      long minutes = (System.currentTimeMillis() - question.getAnswerTime()) / 60000;
      return minutes < 1 ? SResources.getString("status.updatedNow") : HeaderDialog.format("status.updated", SwissArmy.calcStringOfSeconds(minutes * 60));
   }

   private static boolean setShown(Control control, boolean shown) {
      RowData rowData = (RowData)control.getLayoutData();
      if (rowData.exclude != shown) {
         return false;
      }

      rowData.exclude = !shown;
      control.setVisible(shown);
      return true;
   }
}

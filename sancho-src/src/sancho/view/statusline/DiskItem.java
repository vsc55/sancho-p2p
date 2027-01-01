package sancho.view.statusline;

import java.util.Collections;
import java.util.Set;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CLabel;
import org.eclipse.swt.events.MouseAdapter;
import org.eclipse.swt.events.MouseEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import sancho.core.Notice;
import sancho.core.NoticeType;
import sancho.core.Sancho;
import sancho.model.mldonkey.DiskSpace;
import sancho.view.StatusLine;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;

/** Says that the disk of the core is full for as long as it is, because the core only repeats it once an hour. */
public class DiskItem {
   // A new connection gets the old texts too, such as a full disk that has space again.
   private static final int NOTICE_DELAY = 1500;
   private final StatusLine statusLine;
   private final Composite composite;
   private final CLabel label;
   private final Runnable noticeTimer = this::showNotice;
   private Set<DiskSpace.Problem> problems = Collections.emptySet();
   private Set<DiskSpace.Problem> noticedProblems = Collections.emptySet();

   public DiskItem(StatusLine statusLine) {
      this.statusLine = statusLine;
      this.composite = new Composite(statusLine.getStatusline(), 0);
      this.composite.setLayout(WidgetFactory.createGridLayout(2, 0, 0, 0, 0, false));
      this.composite.setLayoutData(new GridData(GridData.VERTICAL_ALIGN_FILL));
      this.label = new CLabel(this.composite, 0);
      this.label.setLayoutData(new GridData(GridData.FILL_VERTICAL));
      this.label.setImage(SResources.getImage("warning"));
      this.label.setText(SResources.getString("sl.disk.full"));
      this.label.addMouseListener(new MouseAdapter() {
         public void mouseUp(MouseEvent event) {
            DiskItem.this.statusLine.repeatNotice(DiskItem.this.getNotice());
         }
      });
      new Label(this.composite, SWT.SEPARATOR | SWT.VERTICAL).setLayoutData(WidgetFactory.createGridData(GridData.FILL_VERTICAL, -1, 0));
      this.setVisible(false);
      this.setConnected(Sancho.hasCollectionFactory());
   }

   public void setConnected(boolean connected) {
      if (connected) {
         this.noticedProblems = Collections.emptySet();
         this.refresh();
      } else {
         // The core itself left because of the disk, so this is why there is no connection.
         boolean shutDown = this.problems.contains(DiskSpace.Problem.SHUTDOWN);
         this.setProblems(shutDown ? Collections.singleton(DiskSpace.Problem.SHUTDOWN) : Collections.emptySet());
         this.noticedProblems = this.problems;
      }
   }

   public void refresh() {
      if (Sancho.hasCollectionFactory()) {
         this.setProblems(Sancho.getCore().getConsoleMessage().getDiskSpace().getProblems());
      }
   }

   private void setProblems(Set<DiskSpace.Problem> newProblems) {
      if (this.label.isDisposed()) {
         return;
      }

      this.problems = newProblems;
      boolean visible = !newProblems.isEmpty();
      this.label.setToolTipText(visible ? this.getText("\n") : "");
      if (((GridData)this.composite.getLayoutData()).exclude == visible) {
         this.setVisible(visible);
         this.composite.getParent().layout();
      }

      this.label.getDisplay().timerExec(NOTICE_DELAY, this.noticeTimer);
   }

   private void setVisible(boolean visible) {
      ((GridData)this.composite.getLayoutData()).exclude = !visible;
      this.composite.setVisible(visible);
   }

   private void showNotice() {
      if (!this.label.isDisposed() && !this.problems.equals(this.noticedProblems)) {
         this.noticedProblems = this.problems;
         this.statusLine.showNotice(this.problems.isEmpty() ? new Notice(NoticeType.INFO, SResources.getString("sl.disk.free")) : this.getNotice());
      }
   }

   private Notice getNotice() {
      return new Notice(NoticeType.WARNING, this.getText(" "));
   }

   private String getText(String separator) {
      StringBuilder text = new StringBuilder(SResources.getString("sl.disk.core"));
      for (DiskSpace.Problem problem : this.problems) {
         text.append(separator).append(SResources.getString(problem.getTextKey()));
      }

      return text.toString();
   }
}

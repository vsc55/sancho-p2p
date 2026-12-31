package sancho.view.preferences;

import java.util.ArrayList;
import java.util.List;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import sancho.utility.VersionInfo;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DialogIcon;

class WinRegPreferencePage extends CPreferencePage {
   // The protocols and the file extensions.
   private final List<AssocRow> rows = new ArrayList<>();
   // false -> write machine-wide (HKEY_CLASSES_ROOT, needs administrator); default true ->
   // write per-user under HKEY_CURRENT_USER\Software\Classes, which needs no elevation.
   private boolean perUser = true;
   private Display display;
   private Shell shell;
   private Button updateButton;

   WinRegPreferencePage() {
      super(
         DialogIcon.WINDOWS, SResources.getString("p.node.windowsRegistry"), SResources.getString("p.info.registry"), PreferenceLoader.getPreferenceStore()
      );
   }

   protected void createContents(Composite parent) {
      this.display = parent.getDisplay();
      this.shell = parent.getShell();
      PreferenceTab tab = new PreferenceTab(this, parent);
      tab.addCheck("checkAssociations", "p.r.general.checkAssociations");
      tab.addGroup("l.protocols");
      this.createRows(tab, false);
      tab.addGroup("l.fileExtensions");
      this.createRows(tab, true);
      tab.addInfo("p.registerInfo");
      tab.addGroup("p.group.registry");
      Button allUsersCheck = new Button(tab.getContent(), SWT.CHECK);
      allUsersCheck.setText(SResources.getString("b.regAllUsers"));
      allUsersCheck.setLayoutData(new GridData(SWT.BEGINNING, SWT.CENTER, false, false, 3, 1));
      allUsersCheck.addListener(SWT.Selection, event -> this.perUser = !allUsersCheck.getSelection());
      this.updateButton = new Button(tab.getContent(), SWT.PUSH);
      this.updateButton.setText(SResources.getString("b.updateRegistry"));
      this.updateButton.setLayoutData(new GridData(SWT.BEGINNING, SWT.CENTER, false, false, 3, 1));
      this.updateButton.addListener(SWT.Selection, event -> this.updateRegistry());
      this.updateButton.setEnabled(false);
      tab.finish();
      // Show which associations already exist (and at what level) on the freshly built page.
      this.refreshStatus();
   }

   private void createRows(PreferenceTab tab, boolean fileExtensions) {
      for (WinRegAssociations.AssocItem item : WinRegAssociations.allItems()) {
         if (item.extension != null == fileExtensions) {
            this.rows.add(new AssocRow(item, tab, () -> this.updateButton.setEnabled(this.hasPendingChanges())));
         }
      }
   }

   private boolean hasPendingChanges() {
      for (AssocRow row : this.rows) {
         if (row.getSelection() != AssocRow.NO_CHANGE) {
            return true;
         }
      }

      return false;
   }

   // Apply the pending register/unregister selections and report the result, then refresh the
   // status labels so they reflect what the registry now contains.
   private void updateRegistry() {
      if (!WinRegAssociations.isWindows()) {
         MessageDialog.openInformation(this.shell, VersionInfo.getName(), SResources.getString("l.regeditWin32Only"));
         return;
      }

      List<WinRegAssociations.RegAction> actions = new ArrayList<>();

      for (AssocRow row : this.rows) {
         if (row.getSelection() == AssocRow.REGISTER) {
            actions.add(new WinRegAssociations.RegAction(row.getItem(), true));
         } else if (row.getSelection() == AssocRow.UNREGISTER) {
            actions.add(new WinRegAssociations.RegAction(row.getItem(), false));
         }
      }

      if (WinRegAssociations.writeAndImport(actions, this.perUser)) {
         MessageDialog.openInformation(this.shell, VersionInfo.getName(), SResources.getString("l.regUpdated"));
      } else {
         MessageDialog.openWarning(this.shell, VersionInfo.getName(), SResources.getString("l.regUpdateFailed"));
      }

      this.rows.forEach(AssocRow::reset);
      this.updateButton.setEnabled(false);
      this.refreshStatus();
   }

   // Query the current association level of every row off the UI thread (each query spawns
   // reg.exe), then update the per-row status labels back on the UI thread.
   private void refreshStatus() {
      if (this.display == null || this.display.isDisposed() || !WinRegAssociations.isWindows()) {
         return;
      }

      final AssocRow[] snapshot = this.rows.toArray(new AssocRow[0]);
      final Display uiDisplay = this.display;
      Thread thread = new Thread(new Runnable() {
         public void run() {
            final WinRegAssociations.Level[] levels = new WinRegAssociations.Level[snapshot.length];

            for (int i = 0; i < snapshot.length; i++) {
               levels[i] = WinRegAssociations.level(snapshot[i].getItem().progId);
            }

            if (uiDisplay.isDisposed()) {
               return;
            }

            uiDisplay.asyncExec(new Runnable() {
               public void run() {
                  for (int i = 0; i < snapshot.length; i++) {
                     snapshot[i].setStatus(levels[i]);
                  }
               }
            });
         }
      });
      thread.setDaemon(true);
      thread.start();
   }

   // A human-readable, localized description of an association's current level: whether it is
   // registered to Sancho or another application, and at user or machine level.
   static String statusText(WinRegAssociations.Level level) {
      switch (level) {
         case SANCHO_USER:
            return "✓ " + SResources.getString("l.assoc.yes") + " " + VersionInfo.getName()
               + " (" + SResources.getString("l.assoc.user") + ")";
         case SANCHO_MACHINE:
            return "✓ " + SResources.getString("l.assoc.yes") + " " + VersionInfo.getName()
               + " (" + SResources.getString("l.assoc.machine") + ")";
         case OTHER_USER:
            return SResources.getString("l.assoc.yes") + " " + SResources.getString("l.assoc.otherApp")
               + " (" + SResources.getString("l.assoc.user") + ")";
         case OTHER_MACHINE:
            return SResources.getString("l.assoc.yes") + " " + SResources.getString("l.assoc.otherApp")
               + " (" + SResources.getString("l.assoc.machine") + ")";
         default:
            return SResources.getString("l.assoc.none");
      }
   }

   // An association: what to do with it when the registry is updated, and how it is now.
   private static class AssocRow {
      static final int NO_CHANGE = 0;
      static final int REGISTER = 1;
      static final int UNREGISTER = 2;
      private final WinRegAssociations.AssocItem item;
      private final Combo combo;
      private final Label statusLabel;

      AssocRow(WinRegAssociations.AssocItem item, PreferenceTab tab, Runnable listener) {
         this.item = item;
         new Label(tab.getContent(), SWT.NONE).setText(item.label);
         this.combo = new Combo(tab.getContent(), SWT.READ_ONLY);
         this.combo.setItems(SResources.getString("b.noChange"), SResources.getString("b.registerLink"), SResources.getString("b.unregisterLink"));
         this.combo.addListener(SWT.Selection, event -> listener.run());
         tab.ignoreWheel(this.combo);
         this.statusLabel = new Label(tab.getContent(), SWT.NONE);
         this.statusLabel.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
         this.statusLabel.setText(SResources.getString("l.assoc.checking"));
         this.reset();
      }

      void reset() {
         this.combo.select(NO_CHANGE);
      }

      void setStatus(WinRegAssociations.Level level) {
         if (!this.statusLabel.isDisposed()) {
            this.statusLabel.setText(statusText(level));
         }
      }

      int getSelection() {
         return this.combo.getSelectionIndex();
      }

      WinRegAssociations.AssocItem getItem() {
         return this.item;
      }
   }
}

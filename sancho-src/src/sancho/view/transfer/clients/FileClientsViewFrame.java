package sancho.view.transfer.clients;

import java.util.concurrent.atomic.AtomicBoolean;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import sancho.model.mldonkey.File;
import sancho.utility.MyObservable;
import sancho.utility.MyObserver;
import sancho.utility.ObjectMap;
import sancho.view.viewFrame.DialogTableViewFrame;

/**
 * The clients of one download in its details, in the same table as the Transfers tab. It has its own list of them: a list
 * tells each change only once, so two tables with the same one would take the changes from each other.
 */
public class FileClientsViewFrame extends DialogTableViewFrame implements MyObserver {
   // A download can have hundreds of clients, which change all the time.
   private static final int UPDATE_MILLISECONDS = 1000;
   private final File file;
   private final ObjectMap fileClients;
   private final ObjectMap clients = new ObjectMap(false);
   private final Runnable changeListener;
   private final Control table;
   private final AtomicBoolean updatePending = new AtomicBoolean();

   public FileClientsViewFrame(Composite composite, File file, Runnable changeListener) {
      super(composite, "l.clients", "tab.transfers.buttonSmall");
      this.file = file;
      this.fileClients = file.getClientWeakMap();
      this.changeListener = changeListener;
      this.copyClients();
      ClientTableView view = new ClientTableView(this, "fileClients", this.clients);
      this.table = view.getTable();
      this.showTable(view);
      view.getViewer().setInput(file);
      this.fileClients.addObserver(this);
      this.table.addDisposeListener(event -> this.fileClients.deleteObserver(this));
   }

   public int getCount() {
      return this.clients.size();
   }

   public int getConnected() {
      return this.file.getConnected();
   }

   public void update(MyObservable observable, Object arg, int type) {
      if (!this.table.isDisposed() && this.updatePending.compareAndSet(false, true)) {
         this.table.getDisplay().asyncExec(() -> {
            if (!this.table.isDisposed()) {
               this.table.getDisplay().timerExec(UPDATE_MILLISECONDS, this::updateClients);
            }
         });
      }
   }

   private void updateClients() {
      if (!this.table.isDisposed()) {
         this.updatePending.set(false);
         this.copyClients();
         this.changeListener.run();
      }
   }

   private void copyClients() {
      for (Object client : this.fileClients.getKeyArray()) {
         this.clients.addOrUpdate(client);
      }

      for (Object client : this.clients.getKeyArray()) {
         if (!this.fileClients.contains(client)) {
            this.clients.remove(client);
         }
      }
   }
}

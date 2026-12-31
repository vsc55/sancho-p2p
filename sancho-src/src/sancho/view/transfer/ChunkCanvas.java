package sancho.view.transfer;

import java.util.ArrayList;
import java.util.List;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.MouseListener;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;
import sancho.model.mldonkey.Client;
import sancho.model.mldonkey.File;
import sancho.model.mldonkey.Network;
import sancho.utility.MyObservable;
import sancho.utility.MyObserver;
import sancho.view.utility.dialogs.ChunkColorDialog;

/** The bar of chunks of the windows with details. A double click on it opens the window of its colors. */
public class ChunkCanvas extends Canvas implements MyObserver {
   private static final int CLIENT_AVAIL_CHANGED = 16;

   // Only used in the UI thread.
   private static final List<ChunkCanvas> OPEN_BARS = new ArrayList<>();

   private final Display display;

   public ChunkCanvas(Composite parent, Client client, File file, Network network) {
      super(parent, SWT.NO_BACKGROUND | SWT.DOUBLE_BUFFERED);
      this.display = parent.getDisplay();
      MyObservable observed = client != null ? client : file;
      observed.addObserver(this);
      OPEN_BARS.add(this);
      this.addListener(SWT.Dispose, event -> {
         observed.deleteObserver(this);
         OPEN_BARS.remove(this);
      });
      this.addPaintListener(event -> ChunkBar.paint(event.gc, this.getClientArea(), client, file, network));
      this.addMouseListener(MouseListener.mouseDoubleClickAdapter(event -> {
         if (new ChunkColorDialog(parent.getShell()).open() == 0) {
            OPEN_BARS.forEach(ChunkCanvas::redraw);
         }
      }));
   }

   public void update(MyObservable observable, Object arg, int id) {
      boolean changed = observable instanceof File || arg == null && id == CLIENT_AVAIL_CHANGED;
      if (changed && !this.display.isDisposed()) {
         this.display.asyncExec(() -> {
            if (!this.isDisposed()) {
               this.redraw();
            }
         });
      }
   }
}

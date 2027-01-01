package sancho.view.utility;

import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.swt.graphics.RGB;
import sancho.view.utility.dialogs.DialogIcon;

/**
 * The picture of a network for the tables, the tabs and the status bar: its line icon with the color of the network, and a
 * mark with the state of its servers.
 */
public class NetworkIcon {
   private static final int SIZE = 16;
   private static final RGB DISABLED = new RGB(176, 176, 176);

   /** What the mark says. The names are the ones of the keys of the pictures. */
   public enum State {
      CONNECTED(null, null),
      DISCONNECTED(DialogIcon.MINUS, new RGB(204, 32, 32)),
      BADCONNECT(DialogIcon.EXCLAMATION, new RGB(214, 137, 0)),
      DISABLED(null, null);

      private final DialogIcon sign;
      private final RGB color;

      State(DialogIcon sign, RGB color) {
         this.sign = sign;
         this.color = color;
      }
   }

   private NetworkIcon() {
   }

   static ImageDescriptor createDescriptor(DialogIcon icon, RGB color, State state) {
      LineIcon lineIcon = new LineIcon(SIZE).draw(icon, state == State.DISABLED ? DISABLED : color);
      return (state.sign == null ? lineIcon : lineIcon.mark(state.sign, state.color)).createDescriptor();
   }
}

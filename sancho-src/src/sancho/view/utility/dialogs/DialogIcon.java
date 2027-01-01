package sancho.view.utility.dialogs;

import java.util.ArrayList;
import java.util.List;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.LineAttributes;
import org.eclipse.swt.graphics.Path;
import org.eclipse.swt.graphics.PathData;
import org.eclipse.swt.graphics.Transform;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;

/**
 * The line icons of the windows. They are drawn, not pictures, so they are sharp with any size, color and display
 * scaling. The coordinates are in a square of 24: M moves, L draws a line, C a curve, O a circle (center and radius) and
 * Z closes the shape.
 */
public enum DialogIcon {
   GEAR("O 12 12 3.2 M 12 2.8 L 12 5.8 M 12 18.2 L 12 21.2 M 2.8 12 L 5.8 12 M 18.2 12 L 21.2 12 M 5.5 5.5 L 7.6 7.6 M 16.4 16.4 L 18.5 18.5 M 5.5 18.5 L 7.6 16.4 M 16.4 7.6 L 18.5 5.5"),
   POWER("M 12 3 L 12 12 M 7.2 6.3 C 4.9 7.8 3.5 10.2 3.5 12.8 C 3.5 17.4 7.3 21 12 21 C 16.7 21 20.5 17.4 20.5 12.8 C 20.5 10.2 19.1 7.8 16.8 6.3"),
   USER("O 12 8 4 M 4.5 20.5 C 4.5 16.3 7.7 13.9 12 13.9 C 16.3 13.9 19.5 16.3 19.5 20.5"),
   USERS("O 9 8.5 3.5 M 2.5 20 C 2.5 16 5.3 13.7 9 13.7 C 12.7 13.7 15.5 16 15.5 20 M 15.5 5.2 C 17 5.6 18.1 6.9 18.1 8.5 C 18.1 10.1 17 11.4 15.5 11.8 M 18 14.3 C 20.2 15.2 21.5 17.2 21.5 20"),
   ADD_USER("O 9.5 8.5 3.5 M 3 20 C 3 16 5.8 13.7 9.5 13.7 C 13.2 13.7 16 16 16 20 M 18.5 7 L 18.5 13 M 15.5 10 L 21.5 10"),
   OWNER("O 8 8 3.5 M 2 20 C 2 16 4.5 14 8 14 C 9.5 14 10.8 14.4 11.8 15.1 M 14 17 L 21.5 17 M 18.5 14 L 21.5 17 L 18.5 20"),
   KEY("O 8 15 4 M 11 12 L 19 4 M 16 7 L 19 10 M 13.5 9.5 L 15.5 11.5"),
   DELETE("M 4 7 L 20 7 M 9 7 L 9 4.5 L 15 4.5 L 15 7 M 6 7 L 7 20 L 17 20 L 18 7 M 10 11 L 10 16.5 M 14 11 L 14 16.5"),
   LINK("M 10 14 C 11.6 15.6 14.1 15.6 15.7 14 L 19.2 10.5 C 20.8 8.9 20.8 6.4 19.2 4.8 C 17.6 3.2 15.1 3.2 13.5 4.8 L 12 6.3 M 14 10 C 12.4 8.4 9.9 8.4 8.3 10 L 4.8 13.5 C 3.2 15.1 3.2 17.6 4.8 19.2 C 6.4 20.8 8.9 20.8 10.5 19.2 L 12 17.7"),
   DOWNLOAD("M 12 4 L 12 17 M 6 11.5 L 12 17.5 L 18 11.5"),
   SERVER("M 4 4 L 20 4 L 20 11 L 4 11 Z M 4 13 L 20 13 L 20 20 L 4 20 Z M 7.5 7.5 L 7.6 7.5 M 7.5 16.5 L 7.6 16.5 M 11 7.5 L 16.5 7.5 M 11 16.5 L 16.5 16.5"),
   PENCIL("M 4 20 L 5 15.5 L 16.5 4 L 20 7.5 L 8.5 19 Z M 14 6.5 L 17.5 10"),
   SAVE("M 12 4 L 12 15 M 7.5 10.5 L 12 15 L 16.5 10.5 M 4 19.5 L 20 19.5"),
   MIRROR("M 7 4 L 7 16 M 3.5 7.5 L 7 4 L 10.5 7.5 M 17 20 L 17 8 M 13.5 16.5 L 17 20 L 20.5 16.5"),
   LEVEL("M 5 20 L 5 14 M 12 20 L 12 9 M 19 20 L 19 4"),
   SHARE("O 6 12 2.5 O 17.5 6 2.5 O 17.5 18 2.5 M 8.3 10.9 L 15.3 7.2 M 8.3 13.1 L 15.3 16.8"),
   FOLDER("M 3 19 L 3 5.5 L 9.5 5.5 L 11.5 8 L 21 8 L 21 19 Z"),
   TORRENT("M 6 4 L 6 12 C 6 15.3 8.7 18 12 18 C 15.3 18 18 15.3 18 12 L 18 4 M 6 8.5 L 9.5 8.5 M 14.5 8.5 L 18 8.5 M 9.5 4 L 9.5 12 C 9.5 13.4 10.6 14.5 12 14.5 C 13.4 14.5 14.5 13.4 14.5 12 L 14.5 4 M 6 4 L 9.5 4 M 14.5 4 L 18 4"),
   TAB("M 3.5 19.5 L 3.5 5.5 L 10.5 5.5 L 12 9.5 L 20.5 9.5 L 20.5 19.5 Z M 16.5 12 L 16.5 17 M 14 14.5 L 19 14.5"),
   WIDTH("M 4 5 L 4 19 M 20 5 L 20 19 M 7.5 12 L 16.5 12 M 10 9.5 L 7.5 12 L 10 14.5 M 14 9.5 L 16.5 12 L 14 14.5"),
   LOCK("M 5 11 L 19 11 L 19 20 L 5 20 Z M 8 11 L 8 8 C 8 5.8 9.8 4 12 4 C 14.2 4 16 5.8 16 8 L 16 11"),
   FILE("M 6 3.5 L 14 3.5 L 18.5 8 L 18.5 20.5 L 6 20.5 Z M 14 3.5 L 14 8 L 18.5 8"),
   CLIENT("M 3.5 5 L 20.5 5 L 20.5 16 L 3.5 16 Z M 9 20 L 15 20 M 12 16 L 12 20"),
   SEARCH("O 10.5 10.5 6 M 15 15 L 20.5 20.5"),
   MUSIC("O 7 17.5 2.7 O 17 15.5 2.7 M 9.7 17.5 L 9.7 6 L 19.7 4 L 19.7 15.5"),
   SPEED("M 4.2 18 C 1.9 13.2 3.2 8.4 6.9 5.9 C 10.4 3.5 15.4 3.9 18.5 7 C 21.5 10 21.9 14.4 19.8 18 M 12 14.5 L 16 9.5 O 12 14.5 1.4"),
   LIST("M 3.5 6 L 5 7.5 L 7.5 4.5 M 3.5 12 L 5 13.5 L 7.5 10.5 M 3.5 18 L 5 19.5 L 7.5 16.5 M 11 6 L 20.5 6 M 11 12 L 20.5 12 M 11 18 L 20.5 18"),
   COLUMNS("M 3.5 5 L 20.5 5 L 20.5 19 L 3.5 19 Z M 9.2 5 L 9.2 19 M 14.8 5 L 14.8 19"),
   PALETTE("M 12 3.5 C 7 3.5 3.5 7.2 3.5 12 C 3.5 16.8 7.2 20.5 11.5 20.5 C 13.3 20.5 13.8 19.2 13.2 18 C 12.4 16.3 13.3 14.8 15.2 14.8 L 17.5 14.8 C 19.5 14.8 20.5 13.5 20.5 11.5 C 20.5 6.8 16.6 3.5 12 3.5 Z M 8 9.5 L 8.1 9.5 M 12 7.5 L 12.1 7.5 M 16 9.5 L 16.1 9.5 M 7.5 14 L 7.6 14"),
   CLOCK("O 12 12 8.5 M 12 7 L 12 12 L 15.5 14"),
   CHECK("M 4.5 12.5 L 9.5 17.5 L 19.5 6.5"),
   STAR("M 12 3.5 L 14.6 9 L 20.5 9.8 L 16.2 13.9 L 17.3 19.8 L 12 16.9 L 6.7 19.8 L 7.8 13.9 L 3.5 9.8 L 9.4 9 Z"),
   BUG("M 8 10 C 8 7.5 9.8 6 12 6 C 14.2 6 16 7.5 16 10 L 16 15 C 16 17.5 14.2 19.5 12 19.5 C 9.8 19.5 8 17.5 8 15 Z M 12 10.5 L 12 19.5 M 9.5 6.8 L 7.5 4 M 14.5 6.8 L 16.5 4 M 8 10.5 L 4 8.5 M 16 10.5 L 20 8.5 M 8 13.5 L 3.5 13.5 M 16 13.5 L 20.5 13.5 M 8.3 16.5 L 4.5 19 M 15.7 16.5 L 19.5 19"),
   GLOBE("O 12 12 9 M 3 12 L 21 12 M 12 3 C 8.6 5.6 7.6 8.6 7.6 12 C 7.6 15.4 8.6 18.4 12 21 M 12 3 C 15.4 5.6 16.4 8.6 16.4 12 C 16.4 15.4 15.4 18.4 12 21"),
   MAIL("M 3 5.5 L 21 5.5 L 21 18.5 L 3 18.5 Z M 3.5 6.5 L 12 13.5 L 20.5 6.5"),
   CODE("M 8 6.5 L 2.8 12 L 8 17.5 M 16 6.5 L 21.2 12 L 16 17.5 M 13.8 4.5 L 10.2 19.5"),
   SHIELD("M 12 3 L 19.5 6 L 19.5 11.5 C 19.5 16 16.5 19.3 12 21 C 7.5 19.3 4.5 16 4.5 11.5 L 4.5 6 Z M 8.7 11.8 L 11.2 14.3 L 15.5 9.8"),
   SLIDERS("M 3.5 7 L 12.5 7 M 17.5 7 L 20.5 7 O 15 7 2.5 M 3.5 17 L 6.5 17 M 11.5 17 L 20.5 17 O 9 17 2.5"),
   PLUG("M 9 3 L 9 8 M 15 3 L 15 8 M 6 8 L 18 8 L 18 11 C 18 14.3 15.3 16.5 12 16.5 C 8.7 16.5 6 14.3 6 11 Z M 12 16.5 L 12 21"),
   WINDOWS("M 3.5 3.5 L 11 3.5 L 11 11 L 3.5 11 Z M 13 3.5 L 20.5 3.5 L 20.5 11 L 13 11 Z M 3.5 13 L 11 13 L 11 20.5 L 3.5 20.5 Z M 13 13 L 20.5 13 L 20.5 20.5 L 13 20.5 Z"),
   TERMINAL("M 3 4.5 L 21 4.5 L 21 19.5 L 3 19.5 Z M 6.5 9 L 9.5 12 L 6.5 15 M 12 15.5 L 17 15.5"),
   CHAT("M 3.5 4.5 L 20.5 4.5 L 20.5 16 L 11.5 16 L 7 20.5 L 7 16 L 3.5 16 Z M 7.5 8.5 L 16.5 8.5 M 7.5 12 L 13.5 12"),
   DONKEY("M 8.4 10.5 C 5 9 3.8 5.5 4.3 2.5 C 7.5 3 10 5.5 10.4 9 M 15.6 10.5 C 19 9 20.2 5.5 19.7 2.5 C 16.5 3 14 5.5 13.6 9 M 10.4 9 C 11.4 8.6 12.6 8.6 13.6 9 M 8.4 10.5 C 7.4 13 7.8 15.5 8 17.5 C 8.3 20 9.8 21.5 12 21.5 C 14.2 21.5 15.7 20 16 17.5 C 16.2 15.5 16.6 13 15.6 10.5 M 8.1 17 C 10 15.6 14 15.6 15.9 17 M 10.3 12.7 L 10.3 12.8 M 13.7 12.7 L 13.7 12.8"),
   DIRECT_CONNECT("M 3 3.5 L 12 3.5 L 12 10.5 L 3 10.5 Z M 12 13.5 L 21 13.5 L 21 20.5 L 12 20.5 Z M 16 7 L 18.5 7 L 18.5 10 M 8 17 L 5.5 17 L 5.5 14"),
   FILE_DOWNLOAD("M 5.5 3 L 14 3 L 18.5 7.5 L 18.5 21 L 5.5 21 Z M 12 9.5 L 12 17 M 8.8 13.8 L 12 17 L 15.2 13.8"),
   LIGHTNING("M 13.5 2.5 L 5 13.5 L 11.3 13.5 L 10.5 21.5 L 19 10.5 L 12.7 10.5 Z"),
   NODES("O 12 12 2.5 O 5 5.5 2 O 19 5.5 2 O 5 18.5 2 O 19 18.5 2 M 6.5 6.9 L 10.2 10.3 M 17.5 6.9 L 13.8 10.3 M 6.5 17.1 L 10.2 13.7 M 17.5 17.1 L 13.8 13.7"),
   TRIANGLE_NODES("O 12 5 2.5 O 5 18.5 2.5 O 19 18.5 2.5 M 10.8 7.2 L 6.2 16.3 M 13.2 7.2 L 17.8 16.3 M 7.5 18.5 L 16.5 18.5"),
   HEADPHONES("M 4 15 L 4 12 C 4 7.6 7.6 4 12 4 C 16.4 4 20 7.6 20 12 L 20 15 M 4 14 L 7.8 14 L 7.8 20 L 4 20 Z M 16.2 14 L 20 14 L 20 20 L 16.2 20 Z"),
   CROSS("M 6 6 L 18 18 M 18 6 L 6 18"),
   QUESTION("M 8 8.8 C 8 6.2 9.8 4.5 12.1 4.5 C 14.5 4.5 16.2 6.1 16.2 8.4 C 16.2 11.3 12 11.6 12 14.8 M 12 19 L 12 19.1"),
   EXCLAMATION("M 12 4.5 L 12 14.5 M 12 19 L 12 19.1"),
   INFO("O 12 12 9 M 12 11 L 12 16.5 M 12 7.5 L 12 7.6"),
   WARNING("M 12 3.5 L 21.5 20 L 2.5 20 Z M 12 10 L 12 14.5 M 12 17.2 L 12 17.3"),
   ERROR("O 12 12 9 M 8.5 8.5 L 15.5 15.5 M 15.5 8.5 L 8.5 15.5"),
   HELP("O 12 12 9 M 9 9.6 C 9 7.9 10.3 6.8 12.1 6.8 C 13.9 6.8 15.1 7.9 15.1 9.4 C 15.1 11.4 12 11.5 12 13.8 M 12 17 L 12 17.1"),
   FORBIDDEN("O 12 12 8.5 M 6 6 L 18 18"),
   PLUS("M 12 4.5 L 12 19.5 M 4.5 12 L 19.5 12"),
   MINUS("M 4.5 12 L 19.5 12"),
   UP("M 12 20 L 12 4.5 M 5.5 11 L 12 4.5 L 18.5 11"),
   DOWN("M 12 4 L 12 19.5 M 5.5 13 L 12 19.5 L 18.5 13"),
   LEFT("M 20 12 L 4.5 12 M 11 5.5 L 4.5 12 L 11 18.5"),
   RIGHT("M 4 12 L 19.5 12 M 13 5.5 L 19.5 12 L 13 18.5"),
   THROUGH("M 3 12 L 15 12 M 9.5 6.5 L 15 12 L 9.5 17.5 M 20 4 L 20 20"),
   WALL("M 3.5 4.5 L 20.5 4.5 L 20.5 19.5 L 3.5 19.5 Z M 3.5 9.5 L 20.5 9.5 M 3.5 14.5 L 20.5 14.5 M 12 4.5 L 12 9.5 M 8 9.5 L 8 14.5 M 16 9.5 L 16 14.5 M 12 14.5 L 12 19.5"),
   REFRESH("M 20 13 C 19.5 17 16.2 20 12 20 C 7.6 20 4 16.4 4 12 C 4 7.6 7.6 4 12 4 C 15 4 17.6 5.6 19.3 8.5 M 19.8 3.5 L 19.5 8.7 L 14.3 8.5"),
   PLAY("M 7 4.5 L 19.5 12 L 7 19.5 Z"),
   PAUSE("M 8 5 L 8 19 M 16 5 L 16 19"),
   COPY("M 8.5 8.5 L 20 8.5 L 20 20.5 L 8.5 20.5 Z M 15.5 8.5 L 15.5 3.5 L 4 3.5 L 4 15.5 L 8.5 15.5"),
   RENAME("M 10.5 7 L 3 7 L 3 17 L 10.5 17 M 19.5 7 L 21.5 7 L 21.5 17 L 19.5 17 M 15 4 L 15 20 M 12.5 4 L 17.5 4 M 12.5 20 L 17.5 20"),
   EXPAND("M 13.5 10.5 L 20 4 M 14 4 L 20 4 L 20 10 M 10.5 13.5 L 4 20 M 4 14 L 4 20 L 10 20"),
   COLLAPSE("M 20.5 3.5 L 14 10 M 14 4.5 L 14 10 L 19.5 10 M 3.5 20.5 L 10 14 M 4.5 14 L 10 14 L 10 19.5"),
   MAXIMIZE("M 4 4 L 20 4 L 20 20 L 4 20 Z M 4 8.5 L 20 8.5"),
   RESTORE("M 4 9 L 15 9 L 15 20 L 4 20 Z M 9 9 L 9 4 L 20 4 L 20 15 L 15 15"),
   SPLIT("M 3.5 4.5 L 20.5 4.5 L 20.5 19.5 L 3.5 19.5 Z M 12 4.5 L 12 19.5"),
   FILTER("M 3.5 4.5 L 20.5 4.5 L 14 12.5 L 14 20 L 10 17.5 L 10 12.5 Z"),
   SORT("M 7 4 L 7 20 M 3 16 L 7 20 L 11 16 M 14 6 L 21 6 M 14 12 L 19 12 M 14 18 L 17 18"),
   EYE("M 2.5 12 C 5 7.5 8.3 5.5 12 5.5 C 15.7 5.5 19 7.5 21.5 12 C 19 16.5 15.7 18.5 12 18.5 C 8.3 18.5 5 16.5 2.5 12 Z O 12 12 2.8"),
   CAMERA("M 3 7.5 L 7.5 7.5 L 9.5 4.5 L 14.5 4.5 L 16.5 7.5 L 21 7.5 L 21 19.5 L 3 19.5 Z O 12 13 3.3"),
   HEART("M 12 20 C 5.5 15.5 3 12.5 3 9 C 3 6.2 5 4.3 7.5 4.3 C 9.5 4.3 11 5.4 12 7.3 C 13 5.4 14.5 4.3 16.5 4.3 C 19 4.3 21 6.2 21 9 C 21 12.5 18.5 15.5 12 20 Z"),
   DROP("M 12 3.5 C 15.5 8 18 11 18 14.5 C 18 18 15.3 20.5 12 20.5 C 8.7 20.5 6 18 6 14.5 C 6 11 8.5 8 12 3.5 Z"),
   BARS("M 4 4 L 4 20 L 20.5 20 M 8.8 16 L 8.8 11 M 13.4 16 L 13.4 6 M 18 16 L 18 9"),
   APPLICATION("M 3 4.5 L 21 4.5 L 21 19.5 L 3 19.5 Z M 3 9.5 L 21 9.5"),
   ARCHIVE("M 3.5 4.5 L 20.5 4.5 L 20.5 9.5 L 3.5 9.5 Z M 5 9.5 L 5 20 L 19 20 L 19 9.5 M 10 13.5 L 14 13.5"),
   DOCUMENT("M 5.5 3 L 14 3 L 18.5 7.5 L 18.5 21 L 5.5 21 Z M 9 11.5 L 15 11.5 M 9 16 L 15 16"),
   PICTURE("M 3.5 4.5 L 20.5 4.5 L 20.5 19.5 L 3.5 19.5 Z M 8.5 9 L 8.6 9 M 4 18 L 9.5 13 L 12.5 15.5 L 16 11.5 L 20.5 16"),
   VIDEO("M 3.5 5 L 20.5 5 L 20.5 19 L 3.5 19 Z M 10 9 L 15 12 L 10 15 Z"),
   DISC("O 12 12 9 O 12 12 2.8"),
   HOME("M 3 11.5 L 12 4 L 21 11.5 M 5.5 9.8 L 5.5 20 L 18.5 20 L 18.5 9.8 M 10 20 L 10 14.5 L 14 14.5 L 14 20"),
   UPDATE("O 12 12 9 M 12 7 L 12 16 M 8.3 12.3 L 12 16 L 15.7 12.3"),
   DIGIT_1("M 8 7.5 L 12.5 4 L 12.5 20 M 8.5 20 L 16.5 20"),
   DIGIT_2("M 7.5 8.5 C 7.5 5.8 9.4 4 12 4 C 14.6 4 16.5 5.8 16.5 8.2 C 16.5 11.5 12 14 7.5 20 L 17 20"),
   DIGIT_3("M 7.5 4 L 16.5 4 L 11.5 10.2 C 14.7 10.2 16.8 12.2 16.8 15 C 16.8 18 14.7 20 11.8 20 C 9.6 20 8 19 7.2 17.2"),
   DIGIT_4("M 14.5 20 L 14.5 4 L 6.5 15.5 L 18 15.5"),
   DIGIT_5("M 16 4 L 8.5 4 L 8 11.2 C 9 10.3 10.3 9.9 11.8 9.9 C 14.8 9.9 16.8 12 16.8 14.9 C 16.8 17.9 14.7 20 11.8 20 C 9.6 20 8 19 7.2 17.3"),
   DIGIT_6("O 12 15 5 M 7.2 13.5 C 7.8 9.5 10.3 6 14.5 4"),
   DIGIT_7("M 7 4 L 17 4 C 13.5 9 11.5 14 11 20"),
   DIGIT_8("O 12 7.8 3.8 O 12 15.8 4.2"),
   DIGIT_9("O 12 9 5 M 16.8 10.5 C 16.2 14.5 13.7 18 9.5 20");

   public static final float GRID = 24;
   private static final float FLATNESS = 0.05F;
   private final String shape;

   DialogIcon(String shape) {
      this.shape = shape;
   }

   public Canvas createCanvas(Composite parent, int size, Color color) {
      Canvas canvas = new Canvas(parent, SWT.NO_FOCUS | SWT.DOUBLE_BUFFERED);
      GridData gridData = new GridData(SWT.BEGINNING, SWT.BEGINNING, false, false);
      gridData.widthHint = size;
      gridData.heightHint = size;
      canvas.setLayoutData(gridData);
      canvas.addPaintListener(event -> this.draw(event.gc, 0, 0, size, color, 2));
      return canvas;
   }

   // The width of the lines is also in the square of 24.
   public void draw(GC gc, int x, int y, int size, Color color, float lineWidth) {
      Transform original = new Transform(gc.getDevice());
      Transform scaled = new Transform(gc.getDevice());
      Path path = new Path(gc.getDevice());

      try {
         gc.getTransform(original);
         gc.getTransform(scaled);
         scaled.translate(x, y);
         scaled.scale(size / GRID, size / GRID);
         gc.setTransform(scaled);
         gc.setAntialias(SWT.ON);
         gc.setForeground(color);
         gc.setLineAttributes(new LineAttributes(lineWidth, SWT.CAP_ROUND, SWT.JOIN_ROUND));
         this.addShape(path);
         gc.drawPath(path);
         gc.setTransform(original);
      } finally {
         path.dispose();
         scaled.dispose();
         original.dispose();
      }
   }

   // The shape as straight lines (x and y of both ends), to make a picture with it.
   public List<float[]> getLines() {
      Path path = new Path(null);
      this.addShape(path);
      Path flatPath = new Path(null, path, FLATNESS);
      PathData data = flatPath.getPathData();
      flatPath.dispose();
      path.dispose();
      List<float[]> lines = new ArrayList<>();
      float[] points = data.points;
      int next = 0;
      float startX = 0;
      float startY = 0;
      float x = 0;
      float y = 0;

      for (byte type : data.types) {
         float toX = startX;
         float toY = startY;
         if (type != SWT.PATH_CLOSE) {
            toX = points[next++];
            toY = points[next++];
         }

         if (type == SWT.PATH_MOVE_TO) {
            startX = toX;
            startY = toY;
         } else {
            lines.add(new float[]{x, y, toX, toY});
         }

         x = toX;
         y = toY;
      }

      return lines;
   }

   private void addShape(Path path) {
      String[] parts = this.shape.split(" ");
      int i = 0;

      while (i < parts.length) {
         String command = parts[i++];
         float[] values = new float[parts.length];
         int count = 0;

         while (i < parts.length && !Character.isLetter(parts[i].charAt(0))) {
            values[count++] = Float.parseFloat(parts[i++]);
         }

         switch (command) {
            case "M":
               path.moveTo(values[0], values[1]);
               break;
            case "L":
               path.lineTo(values[0], values[1]);
               break;
            case "C":
               path.cubicTo(values[0], values[1], values[2], values[3], values[4], values[5]);
               break;
            case "O":
               float radius = values[2];
               path.moveTo(values[0] + radius, values[1]);
               path.addArc(values[0] - radius, values[1] - radius, 2 * radius, 2 * radius, 0, 360);
               break;
            default:
               path.close();
         }
      }
   }
}

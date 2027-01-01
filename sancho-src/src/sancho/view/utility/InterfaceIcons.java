package sancho.view.utility;

import java.util.Map;
import org.eclipse.jface.resource.ImageRegistry;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.widgets.Display;
import sancho.view.utility.dialogs.DialogIcon;

/**
 * The pictures of the actions, the states and the types of file, by the key that the code asks for. Most of them are of a
 * neutral color: green is for what adds or is right, red for what deletes or is wrong and amber for what waits.
 */
final class InterfaceIcons {
   private static final int SIZE = 16;
   private static final int SMALL_SIZE = 12;
   private static final int RATING_DOT_SIZE = 6;
   private static final int TAB_SIZE = 32;
   private static final float TAB_LINE_WIDTH = 1.8F;
   private static final float SMALL_LINE_WIDTH = 2.8F;
   private static final float STATE_RADIUS = 6;

   private static final RGB GREEN = new RGB(34, 139, 70);
   private static final RGB LIGHT_GREEN = new RGB(124, 179, 66);
   private static final RGB RED = new RGB(204, 32, 32);
   private static final RGB ORANGE = new RGB(230, 100, 20);
   private static final RGB AMBER = new RGB(214, 137, 0);
   private static final RGB YELLOW = new RGB(235, 190, 20);
   private static final RGB BLUE = new RGB(31, 111, 191);
   private static final RGB TEAL = new RGB(0, 131, 143);
   private static final RGB PURPLE = new RGB(142, 68, 173);
   private static final RGB GRAY = new RGB(158, 158, 158);
   private static final RGB DARK_NEUTRAL = new RGB(78, 84, 92);
   private static final RGB LIGHT_NEUTRAL = new RGB(205, 208, 212);
   private static final RGB[] RATING_COLORS = {GRAY, RED, ORANGE, YELLOW, LIGHT_GREEN, GREEN};

   private static final Map<String, DialogIcon> TAB_ICONS = Map.of(
      "tab.transfers", DialogIcon.MIRROR,
      "tab.search", DialogIcon.SEARCH,
      "tab.servers", DialogIcon.SERVER,
      "tab.shares", DialogIcon.SHARE,
      "tab.console", DialogIcon.TERMINAL,
      "tab.statistics", DialogIcon.BARS,
      "tab.friends", DialogIcon.USERS,
      "tab.rooms", DialogIcon.CHAT,
      "tab.webbrowser", DialogIcon.GLOBE,
      "tab.status", DialogIcon.SPEED
   );

   private final ImageRegistry registry;
   private final RGB neutral;

   private InterfaceIcons(ImageRegistry registry) {
      this.registry = registry;
      this.neutral = hasDarkBackground() ? LIGHT_NEUTRAL : DARK_NEUTRAL;
   }

   // The real color of the tables: SWT does not paint them dark on Windows, even with the dark theme.
   private static boolean hasDarkBackground() {
      RGB background = Display.getDefault().getSystemColor(SWT.COLOR_LIST_BACKGROUND).getRGB();
      return background.red + background.green + background.blue < 3 * 128;
   }

   static void register(ImageRegistry registry) {
      InterfaceIcons icons = new InterfaceIcons(registry);
      icons.putTabs();
      icons.putActions();
      icons.putSmallIcons();
      icons.putClients();
      icons.putStates();
      icons.putRatings();
      icons.putFileTypes();
   }

   static DialogIcon getTabIcon(String tabId) {
      return TAB_ICONS.get(tabId);
   }

   private void putTabs() {
      TAB_ICONS.forEach((tabId, icon) -> {
         this.put(tabId + ".button", new LineIcon(TAB_SIZE).draw(icon, this.neutral, TAB_LINE_WIDTH));
         this.put(tabId + ".buttonActive", new LineIcon(TAB_SIZE).draw(icon, GREEN, TAB_LINE_WIDTH));
         this.put(tabId + ".buttonSmall", icon, this.neutral);
         this.put(tabId + ".buttonSmallActive", icon, GREEN);
      });
   }

   private void putActions() {
      this.put("plus", DialogIcon.PLUS, GREEN);
      this.put("minus", DialogIcon.MINUS, RED);
      this.put("plus-globe", new LineIcon(SIZE).draw(DialogIcon.GLOBE, this.neutral).mark(DialogIcon.PLUS, GREEN));
      this.put("x", DialogIcon.CROSS, this.neutral);
      this.put("x-light", DialogIcon.CROSS, GRAY);
      this.put("clear", DialogIcon.CROSS, RED);
      this.put("cancel", DialogIcon.DELETE, RED);
      this.put("resume", DialogIcon.PLAY, GREEN);
      this.put("pause", DialogIcon.PAUSE, AMBER);
      this.put("rotate", DialogIcon.REFRESH, this.neutral);
      this.put("copy", DialogIcon.COPY, this.neutral);
      this.put("link", DialogIcon.LINK, this.neutral);
      this.put("download", DialogIcon.DOWN, GREEN);
      this.put("download-selected", DialogIcon.DOWN, AMBER);
      this.put("magnet", DialogIcon.TORRENT, RED);
      this.put("torrent", DialogIcon.TORRENT, this.neutral);
      this.put("history", DialogIcon.CLOCK, this.neutral);
      this.put("rename", DialogIcon.RENAME, this.neutral);
      this.put("commit", DialogIcon.SAVE, GREEN);
      this.put("help", DialogIcon.HELP, BLUE);
      this.put("info", DialogIcon.INFO, BLUE);
      this.put("warning", DialogIcon.WARNING, AMBER);
      this.put("error", DialogIcon.ERROR, RED);
      this.put("check", DialogIcon.CHECK, GREEN);
      this.put("bug", DialogIcon.BUG, this.neutral);
      this.put("comments", DialogIcon.CHAT, this.neutral);
      this.put("preview", DialogIcon.EYE, this.neutral);
      this.put("verify", DialogIcon.SHIELD, this.neutral);
      this.put("checkmark", DialogIcon.CHECK, this.neutral);
      this.put("select-all", DialogIcon.LIST, this.neutral);
      this.put("deselect-all", DialogIcon.LIST, GRAY);
      this.put("heart", DialogIcon.HEART, RED);
      this.put("blacklist", DialogIcon.FORBIDDEN, RED);
      this.put("camera", DialogIcon.CAMERA, this.neutral);
      this.put("graph", DialogIcon.BARS, this.neutral);
      this.put("user", DialogIcon.USER, this.neutral);
      this.put("group", DialogIcon.USERS, this.neutral);
      this.put("file-explorer", DialogIcon.FOLDER, this.neutral);
      this.put("search_small", DialogIcon.SEARCH, this.neutral);
      this.put("search_complete", DialogIcon.SEARCH, GREEN);
      this.put("refine", new LineIcon(SIZE).draw(DialogIcon.FILTER, this.neutral).mark(DialogIcon.CROSS, RED));
      this.put("target", DialogIcon.FILTER, this.neutral);
      this.put("sort", DialogIcon.SORT, this.neutral);
      this.put("priority", DialogIcon.LEVEL, this.neutral);
      this.put("dynamic", DialogIcon.COLUMNS, this.neutral);
      this.put("updown", DialogIcon.MIRROR, this.neutral);
      this.put("speed", DialogIcon.SPEED, this.neutral);
      this.put("toggle", DialogIcon.TAB, this.neutral);
      this.put("split-table", DialogIcon.SPLIT, this.neutral);
      this.put("expandall", DialogIcon.EXPAND, this.neutral);
      this.put("collapseall", DialogIcon.COLLAPSE, this.neutral);
      this.put("maximize", DialogIcon.MAXIMIZE, this.neutral);
      this.put("restore", DialogIcon.RESTORE, this.neutral);
      this.put("transparency", DialogIcon.DROP, this.neutral);
      this.put("preferences", DialogIcon.GEAR, this.neutral);
      this.put("cabinet", DialogIcon.SERVER, this.neutral);
      this.put("volume", DialogIcon.DISC, this.neutral);
      this.put("menu-connect", DialogIcon.PLUG, GREEN);
      this.put("menu-disconnect", new LineIcon(SIZE).draw(DialogIcon.PLUG, this.neutral).mark(DialogIcon.CROSS, RED));
      this.put("nuke", DialogIcon.POWER, RED);
      this.put("home", DialogIcon.HOME, this.neutral);
      this.put("update", DialogIcon.UPDATE, GREEN);
      this.put("earth", DialogIcon.GLOBE, this.neutral);
      this.put("web-link", DialogIcon.GLOBE, BLUE);
      this.put("bookmark", DialogIcon.STAR, AMBER);
      this.put("page-back", DialogIcon.LEFT, this.neutral);
      this.put("page-forward", DialogIcon.RIGHT, this.neutral);
      this.put("page-refresh", DialogIcon.REFRESH, this.neutral);
      this.put("page-stop", DialogIcon.CROSS, RED);
      DialogIcon[] digits = {
         DialogIcon.DIGIT_1, DialogIcon.DIGIT_2, DialogIcon.DIGIT_3, DialogIcon.DIGIT_4, DialogIcon.DIGIT_5,
         DialogIcon.DIGIT_6, DialogIcon.DIGIT_7, DialogIcon.DIGIT_8, DialogIcon.DIGIT_9
      };

      for (int i = 0; i < digits.length; i++) {
         this.put(String.valueOf(i + 1), digits[i], this.neutral);
      }
   }

   private void putSmallIcons() {
      this.putSmall("clear-12", DialogIcon.CROSS, RED);
      this.putSmall("folder-12", DialogIcon.FOLDER, this.neutral);
      this.putSmall("console-12", DialogIcon.TERMINAL, this.neutral);
      this.putSmall("server-12", DialogIcon.SERVER, this.neutral);
      this.putSmall("web-link-12", DialogIcon.GLOBE, this.neutral);
      this.putSmall("http-add", DialogIcon.PLUS, GREEN);
      this.putSmall("new-message", DialogIcon.MAIL, AMBER);
      this.putSmall("up_arrow_green", DialogIcon.UP, GREEN);
      this.putSmall("up_arrow_blue", DialogIcon.UP, BLUE);
      this.putSmall("rateDownArrow", DialogIcon.DOWN, GREEN);
      this.putSmall("rateUpArrow", DialogIcon.UP, RED);
      this.putSmall("RedCrossSmall", DialogIcon.CROSS, RED);
   }

   private void putClients() {
      this.put("client", DialogIcon.USER, this.neutral);
      this.put("client_check", new LineIcon(SIZE).draw(DialogIcon.USER, this.neutral).mark(DialogIcon.CHECK, GREEN));
      this.put("client_friend", new LineIcon(SIZE).draw(DialogIcon.USER, this.neutral).filledMark(DialogIcon.HEART, RED));
      this.put("client_friend_check", new LineIcon(SIZE).draw(DialogIcon.USER, GREEN).filledMark(DialogIcon.HEART, RED));
      this.put("client_unknown", DialogIcon.HELP, GRAY);
      this.put("f_--", DialogIcon.GLOBE, GRAY);
      this.put("FriendsButtonSmall", DialogIcon.USER, GREEN);
      this.put("FriendsButtonSmallPlus", new LineIcon(SIZE).draw(DialogIcon.USER, GREEN).mark(DialogIcon.PLUS, GREEN));
      this.put("FriendsButtonSmallBW", DialogIcon.USER, GRAY);
      this.put("FriendsButtonSmallBWPlus", new LineIcon(SIZE).draw(DialogIcon.USER, GRAY).mark(DialogIcon.PLUS, GRAY));
      this.put("direct", DialogIcon.THROUGH, GREEN);
      this.put("firewalled", DialogIcon.WALL, RED);
   }

   private void putStates() {
      this.put("blank-16", new LineIcon(SIZE));
      this.put("bulb-green", new LineIcon(SIZE).dot(GREEN, STATE_RADIUS));
      this.put("bulb-red", new LineIcon(SIZE).dot(RED, STATE_RADIUS));
      this.put("bulb-grey", new LineIcon(SIZE).dot(GRAY, STATE_RADIUS));
      this.put("ep_transferring", new LineIcon(SIZE).draw(DialogIcon.USER, GREEN).mark(DialogIcon.DOWN, GREEN));
      this.put("ep_connected", new LineIcon(SIZE).draw(DialogIcon.USER, GREEN).mark(DialogIcon.CHECK, GREEN));
      this.put("ep_connecting", new LineIcon(SIZE).draw(DialogIcon.USER, ORANGE).mark(DialogIcon.RIGHT, ORANGE));
      this.put("ep_asking", new LineIcon(SIZE).draw(DialogIcon.USER, AMBER).mark(DialogIcon.PAUSE, AMBER));
      this.put("ep_noneeded", new LineIcon(SIZE).draw(DialogIcon.USER, GRAY).mark(DialogIcon.MINUS, RED));
      this.put("ep_unknown", DialogIcon.HELP, GRAY);
      this.put("priorityhigh", DialogIcon.UP, GREEN);
      this.put("prioritynormal", DialogIcon.MINUS, GRAY);
      this.put("prioritylow", DialogIcon.DOWN, AMBER);
   }

   private void putRatings() {
      this.put("epRatingPoor", this.createSignal(1, RED));
      this.put("epRatingFair", this.createSignal(2, AMBER));
      this.put("epRatingGood", this.createSignal(3, LIGHT_GREEN));
      this.put("epRatingExcellent", this.createSignal(4, GREEN));
      this.put("epRatingFake", DialogIcon.WARNING, RED);

      for (int rating = 0; rating < RATING_COLORS.length; rating++) {
         LineIcon star = new LineIcon(SIZE);
         this.put("filerating" + rating, rating == 0 ? star.draw(DialogIcon.STAR, GRAY) : star.fill(DialogIcon.STAR, RATING_COLORS[rating]));
         this.put("dotrating" + rating, new LineIcon(RATING_DOT_SIZE).dot(RATING_COLORS[rating], DialogIcon.GRID / 2));
      }
   }

   // Four bars, as the ones of the coverage of a telephone.
   private LineIcon createSignal(int level, RGB color) {
      LineIcon icon = new LineIcon(SIZE);

      for (int bar = 0; bar < 4; bar++) {
         float x = 3.75F + bar * 5.5F;
         icon.line(x, 20, x, 16 - bar * 4, bar < level ? color : GRAY, 3);
      }

      return icon;
   }

   private void putFileTypes() {
      this.put("ft_application", DialogIcon.APPLICATION, this.neutral);
      this.put("ft_archive", DialogIcon.ARCHIVE, AMBER);
      this.put("ft_disc", DialogIcon.DISC, TEAL);
      this.put("ft_document", DialogIcon.DOCUMENT, BLUE);
      this.put("ft_image", DialogIcon.PICTURE, GREEN);
      this.put("ft_info", DialogIcon.INFO, BLUE);
      this.put("ft_list", DialogIcon.LIST, this.neutral);
      this.put("ft_pdf", DialogIcon.DOCUMENT, RED);
      this.put("ft_sound", DialogIcon.MUSIC, PURPLE);
      this.put("ft_torrent", DialogIcon.TORRENT, ORANGE);
      this.put("ft_unknown", DialogIcon.FILE, GRAY);
      this.put("ft_video", DialogIcon.VIDEO, BLUE);
   }

   private void put(String key, DialogIcon icon, RGB color) {
      this.put(key, new LineIcon(SIZE).draw(icon, color));
   }

   private void putSmall(String key, DialogIcon icon, RGB color) {
      this.put(key, new LineIcon(SMALL_SIZE).draw(icon, color, SMALL_LINE_WIDTH));
   }

   private void put(String key, LineIcon icon) {
      this.registry.put(key, icon.createDescriptor());
   }
}

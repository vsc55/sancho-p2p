package sancho.view.console;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.StyleRange;
import org.eclipse.swt.custom.StyledText;
import org.eclipse.swt.custom.StyledTextContent;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.widgets.Display;
import sancho.core.Sancho;
import sancho.model.mldonkey.ConsoleMessage;
import sancho.utility.MyObservable;
import sancho.utility.MyObserver;
import sancho.view.preferences.PreferenceLoader;

// The text of a console. Several consoles can show the same one: each has its own scroll and selection, and SWT
// shares the text between them but not its styles, so these are set in each one. All of it is for the UI thread,
// except update().
public class ConsoleBuffer implements MyObserver {
   private static final Pattern URL = Pattern.compile(
      "(\"http://.+?\")|(http://[^\\s]+)|(www.[^\\s]+)|([\\d]{1,3}[.][\\d]{1,3}[.][\\d]{1,3}[.][\\d]{1,3}[:][\\d]{1,4})|([\\d]{1,3}[.][\\d]{1,3}[.][\\d]{1,3}[.][\\d]{1,3})",
      Pattern.CASE_INSENSITIVE
   );
   // The core has no mark for these lines, so they are recognized by their fixed English text.
   // "CommandCloseSocket" only means that the user typed a command to close the connection.
   private static final Pattern ERROR_LINE = Pattern.compile(
      "^(?!from_gui: exception .*CommandCloseSocket)(?:You are not allowed to |Failure: |Error:? |Exception |from_gui: exception "
         + "|Unable to match URL : |Unable to download : |Unknown URL protocol |url not added to web_infos: |https addresses are not supported"
         + "|.* not downloaded: |requesting web_infos .*\\(no: |No such command |Bad number of |No file number |Too many failed logins, try again in "
         + "|Option .* does not exist|.* paused, exception ).*$",
      Pattern.MULTILINE
   );
   private static final Pattern WARNING_LINE = Pattern.compile(
      "^(?!.* has enough space again)(?:WARNING: |SECURITY WARNING: |(?:Temp|Base|Logfile) directory is full|DNS resolution does not work|tracker added, but only ).*$",
      Pattern.MULTILINE
   );
   // Some more than necessary, to not do it for each text.
   private static final int EXTRA_DROPPED_LINES = 5;
   private final Display display = Display.getCurrent();
   private final List<View> views = new ArrayList<>();
   private final List<String> commands = new ArrayList<>();
   private int commandMark;
   private StyledTextContent content;

   void addView(StyledText text) {
      if (this.content == null) {
         this.content = text.getContent();
      } else {
         text.setContent(this.content);
         if (!this.views.isEmpty()) {
            text.setStyleRanges(this.views.get(0).text.getStyleRanges());
         }
      }

      View view = new View(text);
      this.views.add(view);
      text.addListener(SWT.Resize, event -> view.resized());
      text.addDisposeListener(event -> this.views.remove(view));
   }

   // The texts of the core, from now on and the ones that nobody has read.
   public void observeCore() {
      if (Sancho.hasCollectionFactory()) {
         ConsoleMessage consoleMessage = Sancho.getCore().getConsoleMessage();
         consoleMessage.addObserver(this);
         this.appendCoreTextLater(consoleMessage.getMessage());
      }
   }

   public void update(MyObservable observable, Object value, int flags) {
      if (observable instanceof ConsoleMessage) {
         this.appendCoreTextLater((String)value);
      }
   }

   private void appendCoreTextLater(String text) {
      if (!this.display.isDisposed()) {
         this.display.asyncExec(() -> this.appendCoreText(text));
      }
   }

   // For text written by the core, not for chats: there anybody could write such a line.
   private void appendCoreText(String coreText) {
      String text = getLastLines(coreText, getMaxLines());
      this.append(text, start -> {
         this.highlightLines(start, text, ERROR_LINE, "consoleError");
         this.highlightLines(start, text, WARNING_LINE, "consoleWarning");
      });
   }

   public void append(String text) {
      this.append(text, start -> {});
   }

   // The console where the user typed it goes to the end.
   void appendInput(String text, StyledText typedIn) {
      this.append(
         text + typedIn.getLineDelimiter(),
         start -> this.setStyle(start, text.length(), PreferenceLoader.loadColor("consoleHighlight"), SWT.NORMAL)
      );
      View.scrollToEnd(typedIn);
   }

   private void append(String text, IntConsumer styler) {
      if (text.isEmpty() || this.views.isEmpty()) {
         return;
      }

      this.views.forEach(View::savePosition);
      int start = this.content.getCharCount();
      this.content.replaceTextRange(start, 0, text);
      if (PreferenceLoader.loadBoolean("consoleUnderlineURLs")) {
         this.underlineURLs(start, text);
      }

      styler.accept(start);
      this.dropFirstLines();
      this.views.forEach(View::restorePosition);
   }

   private void dropFirstLines() {
      int lines = this.content.getLineCount() - getMaxLines();
      if (lines > 0) {
         int dropped = lines + EXTRA_DROPPED_LINES;
         this.views.forEach(view -> view.linesDropped(dropped));
         this.content.replaceTextRange(0, this.content.getOffsetAtLine(dropped), "");
      }
   }

   public void clear() {
      this.content.replaceTextRange(0, this.content.getCharCount(), "");
   }

   private static int getMaxLines() {
      return PreferenceLoader.loadInt("consoleMaxLines");
   }

   private static String getLastLines(String text, int count) {
      int start = text.length();
      for (int i = 0; i <= count && start != -1; i++) {
         start = text.lastIndexOf('\n', start - 1);
      }

      return text.substring(start + 1);
   }

   private void underlineURLs(int base, String text) {
      Matcher matcher = URL.matcher(text);
      while (matcher.find()) {
         String match = matcher.group();
         int start = matcher.start();
         int end = matcher.end();
         if (match.startsWith("\"")) {
            start++;
         }

         if (match.endsWith("\"") || match.endsWith(".") || match.endsWith(",") || match.endsWith("?")) {
            end--;
         }

         if (end - start > 1) {
            for (View view : this.views) {
               StyleRange styleRange = new StyleRange();
               styleRange.start = base + start;
               styleRange.length = end - start;
               styleRange.underline = true;
               view.text.setStyleRange(styleRange);
            }
         }
      }
   }

   private void highlightLines(int base, String text, Pattern pattern, String colorKey) {
      Matcher matcher = pattern.matcher(text);
      while (matcher.find()) {
         this.setStyle(base + matcher.start(), matcher.end() - matcher.start(), PreferenceLoader.loadColor(colorKey), SWT.BOLD);
      }
   }

   private void setStyle(int start, int length, Color color, int fontStyle) {
      if (length > 0) {
         this.views.forEach(view -> setStyle(view.text, start, length, color, fontStyle));
      }
   }

   // The underlined addresses inside are still underlined.
   private static void setStyle(StyledText text, int start, int length, Color color, int fontStyle) {
      StyleRange[] underlined = text.getStyleRanges(start, length);
      text.setStyleRange(new StyleRange(start, length, color, null, fontStyle));
      for (StyleRange styleRange : underlined) {
         styleRange.foreground = color;
         styleRange.fontStyle = fontStyle;
         text.setStyleRange(styleRange);
      }
   }

   void addCommand(String command) {
      if (!command.isEmpty()) {
         this.commands.remove(command);
         this.commands.add(command);
         this.commandMark = this.commands.size() - 1;
      }
   }

   // Null if there are none.
   String getPreviousCommand() {
      if (this.commands.isEmpty()) {
         return null;
      }

      if (this.commandMark < 0 || this.commandMark >= this.commands.size()) {
         this.commandMark = this.commands.size() - 1;
      }

      return this.commands.get(this.commandMark--);
   }

   String getNextCommand() {
      if (this.commands.isEmpty()) {
         return null;
      }

      if (this.commandMark < 0 || this.commandMark >= this.commands.size()) {
         this.commandMark = 0;
      }

      return this.commands.get(this.commandMark++);
   }

   // A console that is at the end stays there with a new text or another size. The others do not move.
   private static class View {
      private final StyledText text;
      private int height;
      private boolean follows;
      private int topPixel;

      View(StyledText text) {
         this.text = text;
      }

      private boolean isAtEnd(int height) {
         return height == 0 || this.text.getLinePixel(this.text.getLineCount()) <= height + this.text.getLineHeight() / 2;
      }

      void savePosition() {
         this.follows = this.isAtEnd(this.text.getClientArea().height);
         this.topPixel = this.text.getTopPixel();
      }

      void linesDropped(int count) {
         this.topPixel = Math.max(0, this.topPixel - this.text.getTopPixel() - this.text.getLinePixel(count));
      }

      void restorePosition() {
         if (this.follows) {
            scrollToEnd(this.text);
         } else if (this.text.getTopPixel() != this.topPixel) {
            this.text.setTopPixel(this.topPixel);
         }
      }

      void resized() {
         int newHeight = this.text.getClientArea().height;
         if (this.height == 0 || this.isAtEnd(Math.max(this.height, newHeight))) {
            scrollToEnd(this.text);
         }

         this.height = newHeight;
      }

      static void scrollToEnd(StyledText text) {
         text.setTopPixel(text.getTopPixel() + Math.max(0, text.getLinePixel(text.getLineCount())));
      }
   }
}

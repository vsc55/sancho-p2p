package sancho.core;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.HeaderDialog;

/**
 * A text that Sancho shows for a few seconds in the status bar. The notifications of the system have it in two parts, if
 * it has them: what happens, and with what.
 */
public record Notice(NoticeType type, String text, String heading, String detail) {
   private static final Pattern TWO_PARTS = Pattern.compile("(.+?)\\s*[:.\uFF1A\u3002]\\s*\\{0\\}");

   // Without parts.
   public Notice(NoticeType type, String text) {
      this(type, text, "", text);
   }

   // The heading is what the text has before a value at its end.
   public static Notice format(NoticeType type, String key, String value) {
      String text = HeaderDialog.format(key, value);
      Matcher matcher = TWO_PARTS.matcher(SResources.getString(key));
      return matcher.matches() ? new Notice(type, text, matcher.group(1), value) : new Notice(type, text);
   }
}

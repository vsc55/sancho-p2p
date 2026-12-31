package sancho.core;

/** A text that Sancho shows for a few seconds in the status bar. */
public class Notice {
   private final String text;

   public Notice(String text) {
      this.text = text;
   }

   public String getText() {
      return this.text;
   }
}

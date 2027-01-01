package sancho.view.status;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import sancho.core.Notice;
import sancho.core.NoticeType;

/** The notices that the status bar has shown since Sancho started, the last one first. They are not saved. */
public class NoticeHistory {
   private static final int MAXIMUM = 500;
   private final List<Entry> entries = new ArrayList<>();
   private Runnable onChange = () -> {};

   public record Entry(LocalDateTime time, NoticeType type, String text) {
   }

   public void add(Notice notice) {
      this.entries.add(0, new Entry(LocalDateTime.now(), notice.type(), notice.text()));
      if (this.entries.size() > MAXIMUM) {
         this.entries.remove(MAXIMUM);
      }

      this.onChange.run();
   }

   public void clear() {
      this.entries.clear();
      this.onChange.run();
   }

   public List<Entry> getEntries() {
      return Collections.unmodifiableList(this.entries);
   }

   public void setOnChange(Runnable onChange) {
      this.onChange = onChange;
   }
}

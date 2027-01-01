package sancho.view.preferences;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import org.eclipse.swt.widgets.Display;
import sancho.core.Notice;
import sancho.core.NoticeType;
import sancho.core.Sancho;

/**
 * Makes the scheduled copies of the settings: when Sancho opens, when it closes, and every so often. They are in another
 * thread, because the folder can be in a computer that does not answer.
 */
class CopyScheduler {
   // It looks at the clock, so that it is also right after the computer sleeps or the options change.
   private static final int CHECK_DELAY = 60000;
   private static final int CLOSE_TIMEOUT = 10000;
   // There is no window to tell it when Sancho closes, so it is told the next time.
   private static final String FAILED = "copyFailed";
   private final SettingsStore store;
   // The last copy, or the last time that nothing had changed. Null until the first answer of the folder.
   private volatile LocalDateTime lastTime;

   CopyScheduler(SettingsStore store) {
      this.store = store;
   }

   void start(Display display) {
      boolean copyNow = this.store.getBoolean("copyOnOpen");
      boolean hasFailed = this.store.getBoolean(FAILED);
      this.store.setToDefault(FAILED);
      this.run(() -> {
         SettingsCopies.Copy last = SettingsCopies.getLast(this.store.getCopies(), SettingsCopies.Kind.SCHEDULED);
         this.lastTime = last == null ? LocalDateTime.MIN : last.time();
         if (copyNow) {
            this.makeCopyOrTell();
         } else if (hasFailed) {
            this.tellFailure();
         }
      });
      display.timerExec(CHECK_DELAY, () -> this.check(display));
   }

   private Thread run(Runnable action) {
      Thread thread = new Thread(action, "settings copies");
      thread.setDaemon(true);
      thread.start();
      return thread;
   }

   private void check(Display display) {
      LocalDateTime nextTime = this.getNextTime();
      if (nextTime != null && !nextTime.isAfter(LocalDateTime.now())) {
         this.lastTime = LocalDateTime.now();
         PreferenceLoader.saveStore();
         this.run(this::makeCopyOrTell);
      }

      display.timerExec(CHECK_DELAY, () -> this.check(display));
   }

   // The settings are saved already. It does not wait for ever for the folder.
   void stop() {
      if (this.store.getBoolean("copyOnClose")) {
         AtomicBoolean isMade = new AtomicBoolean();
         Thread thread = this.run(() -> isMade.set(this.makeCopy()));

         try {
            thread.join(CLOSE_TIMEOUT);
         } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
         }

         if (!isMade.get()) {
            this.store.setValue(FAILED, true);
            PreferenceLoader.saveStore();
         }
      }
   }

   private boolean makeCopy() {
      this.lastTime = LocalDateTime.now();

      try {
         this.store.makeScheduledCopy();
         return true;
      } catch (IOException exception) {
         exception.printStackTrace();
         return false;
      }
   }

   private void makeCopyOrTell() {
      if (!this.makeCopy()) {
         this.tellFailure();
      }
   }

   private void tellFailure() {
      Sancho.showNotice(Notice.format(NoticeType.ERROR, "copies.notMade", this.store.getCopyFolder().getPath()));
   }

   // Null if they are not made every so often. It is now if it was time for one while Sancho was closed.
   LocalDateTime getNextTime() {
      LocalDateTime last = this.lastTime;
      if (last == null || !this.store.getBoolean("copyOnInterval")) {
         return null;
      }

      LocalDateTime now = LocalDateTime.now();
      // A time that has not come yet is of a clock that was wrong.
      if (last.equals(LocalDateTime.MIN) || last.isAfter(now)) {
         return now;
      }

      LocalDateTime next = last.plus(Math.max(1, this.store.getInt("copyInterval")), this.getUnit());
      return next.isBefore(now) ? now : next;
   }

   private ChronoUnit getUnit() {
      try {
         return ChronoUnit.valueOf(this.store.getString("copyIntervalUnit").toUpperCase(Locale.ROOT));
      } catch (IllegalArgumentException exception) {
         return ChronoUnit.HOURS;
      }
   }
}

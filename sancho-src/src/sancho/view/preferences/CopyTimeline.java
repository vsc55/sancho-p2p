package sancho.view.preferences;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Event;
import sancho.view.preferences.SettingsCopies.Copy;
import sancho.view.preferences.SettingsCopies.Kind;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.HeaderDialog;

/**
 * The copies of the settings in a line of time, each kind in its own row. The ones that do not fit side by side are
 * together in one mark, with how many they are. The table below has the same copies, for the keyboard.
 */
class CopyTimeline extends Canvas {
   enum Range {
      WEEK,
      MONTH,
      ALL
   }

   private record Mark(int x, int y, List<Copy> copies) {
   }

   static final int MARK_SIZE = 11;
   private static final int GROUP_SIZE = 19;
   private static final int ROW_PADDING = 8;
   private static final int TICK = 6;
   private static final int DAY_LABELS = 8;
   private static final int WEEK_LABELS = 75;
   private static final int MONTH_LABELS = 800;
   private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd/MM");
   private final Consumer<Copy> selectionListener;
   private final List<Copy> copies = new ArrayList<>();
   private final List<Copy> selectedCopies = new ArrayList<>();
   private Range range = Range.ALL;

   CopyTimeline(Composite parent, Consumer<Copy> selectionListener) {
      super(parent, SWT.DOUBLE_BUFFERED | SWT.NO_FOCUS);
      this.selectionListener = selectionListener;
      this.setBackground(this.getDisplay().getSystemColor(SWT.COLOR_LIST_BACKGROUND));
      this.addListener(SWT.Paint, event -> this.paint(event.gc));
      this.addListener(SWT.Resize, event -> this.redraw());
      this.addListener(SWT.MouseDown, this::mouseDown);
      this.addListener(SWT.MouseMove, this::mouseMove);
   }

   void setCopies(List<Copy> shownCopies) {
      this.copies.clear();
      this.copies.addAll(shownCopies);
      this.redraw();
   }

   void setRange(Range range) {
      this.range = range;
      this.redraw();
   }

   void setSelection(Collection<Copy> selection) {
      this.selectedCopies.clear();
      this.selectedCopies.addAll(selection);
      this.redraw();
   }

   LocalDate getFirstDay() {
      LocalDate today = LocalDate.now();
      LocalDate week = today.minusDays(6);
      if (this.range == Range.WEEK) {
         return week;
      }

      if (this.range == Range.MONTH) {
         return today.minusDays(29);
      }

      LocalDate first = this.copies.stream().map(copy -> copy.time().toLocalDate()).min(LocalDate::compareTo).orElse(week);
      return first.isAfter(week) ? week : first;
   }

   // After today only if the clock was wrong.
   LocalDate getLastDay() {
      LocalDate today = LocalDate.now();
      LocalDate last = this.copies.stream().map(copy -> copy.time().toLocalDate()).max(LocalDate::compareTo).orElse(today);
      return this.range == Range.ALL && last.isAfter(today) ? last : today;
   }

   public Point computeSize(int widthHint, int heightHint, boolean changed) {
      this.checkWidget();
      int height = this.getFontHeight() + Kind.values().length * this.getRowHeight() + TICK + this.getFontHeight() + 8;
      return new Point(widthHint == SWT.DEFAULT ? 400 : widthHint, heightHint == SWT.DEFAULT ? height : heightHint);
   }

   private int getFontHeight() {
      GC gc = new GC(this);
      int height = gc.getFontMetrics().getHeight();
      gc.dispose();
      return height;
   }

   private int getRowHeight() {
      return Math.max(GROUP_SIZE + 4, this.getFontHeight() + ROW_PADDING);
   }

   private int getLeft() {
      GC gc = new GC(this);
      int width = 0;

      for (Kind kind : Kind.values()) {
         width = Math.max(width, gc.textExtent(kind.getText()).x);
      }

      gc.dispose();
      return width + 16;
   }

   private int getX(LocalDateTime time) {
      LocalDateTime start = this.getFirstDay().atStartOfDay();
      double part = (double)Duration.between(start, time).toSeconds() / Duration.between(start, this.getLastDay().plusDays(1).atStartOfDay()).toSeconds();
      int left = this.getLeft() + MARK_SIZE;
      return left + (int)Math.round(part * (this.getClientArea().width - GROUP_SIZE - left));
   }

   private int getY(Kind kind) {
      return this.getFontHeight() + kind.ordinal() * this.getRowHeight() + this.getRowHeight() / 2;
   }

   private List<Mark> getMarks() {
      List<Mark> marks = new ArrayList<>();
      LocalDateTime start = this.getFirstDay().atStartOfDay();

      for (Kind kind : Kind.values()) {
         List<Copy> group = new ArrayList<>();

         // The last ones are first.
         for (Copy copy : this.copies) {
            if (copy.kind() == kind && !copy.time().isBefore(start)) {
               if (!group.isEmpty() && this.getX(group.get(group.size() - 1).time()) - this.getX(copy.time()) > MARK_SIZE + 2) {
                  marks.add(this.createMark(group));
                  group = new ArrayList<>();
               }

               group.add(copy);
            }
         }

         if (!group.isEmpty()) {
            marks.add(this.createMark(group));
         }
      }

      return marks;
   }

   private Mark createMark(List<Copy> group) {
      int x = (this.getX(group.get(0).time()) + this.getX(group.get(group.size() - 1).time())) / 2;
      return new Mark(x, this.getY(group.get(0).kind()), group);
   }

   private Mark getMark(int x, int y) {
      Mark found = null;

      for (Mark mark : this.getMarks()) {
         int distance = Math.abs(mark.x() - x);
         if (distance <= GROUP_SIZE / 2 + 1 && Math.abs(mark.y() - y) <= GROUP_SIZE / 2 + 1 && (found == null || distance < Math.abs(found.x() - x))) {
            found = mark;
         }
      }

      return found;
   }

   private void mouseDown(Event event) {
      Mark mark = this.getMark(event.x, event.y);
      if (event.button == 1 && mark != null) {
         this.selectionListener.accept(mark.copies().get(0));
      }
   }

   private void mouseMove(Event event) {
      Mark mark = this.getMark(event.x, event.y);
      this.setCursor(mark == null ? null : this.getDisplay().getSystemCursor(SWT.CURSOR_HAND));
      String text = null;
      if (mark != null) {
         Copy last = mark.copies().get(0);
         Copy first = mark.copies().get(mark.copies().size() - 1);
         text = first == last ? last.getShownTime() : mark.copies().size() + ": " + HeaderDialog.format("copies.range", first.getShownTime(), last.getShownTime());
      }

      if (!Objects.equals(text, this.getToolTipText())) {
         this.setToolTipText(text);
      }
   }

   private static Color getColor(Kind kind, Color background) {
      return switch (kind) {
         case SCHEDULED -> HeaderDialog.Tone.NORMAL.getColor(background);
         case MANUAL -> HeaderDialog.Tone.INFORMATION.getColor(background);
         case VERSION -> HeaderDialog.Tone.WARNING.getColor(background);
      };
   }

   // Each kind has its shape too, because the color is not enough for everybody.
   static void drawMark(GC gc, Kind kind, int x, int y, Color background) {
      int half = MARK_SIZE / 2;
      gc.setAntialias(SWT.ON);
      gc.setBackground(getColor(kind, background));
      switch (kind) {
         case SCHEDULED -> gc.fillOval(x - half, y - half, MARK_SIZE, MARK_SIZE);
         case MANUAL -> gc.fillRectangle(x - half, y - half, MARK_SIZE, MARK_SIZE);
         case VERSION -> gc.fillPolygon(new int[]{x, y - half - 1, x + half + 1, y, x, y + half + 1, x - half - 1, y});
      }
   }

   private void paint(GC gc) {
      Color background = this.getBackground();
      Color foreground = this.getDisplay().getSystemColor(SWT.COLOR_LIST_FOREGROUND);
      int width = this.getClientArea().width;
      int left = this.getLeft();
      int axis = this.getFontHeight() + Kind.values().length * this.getRowHeight();
      gc.setForeground(foreground);

      for (Kind kind : Kind.values()) {
         int y = this.getY(kind);
         gc.drawText(kind.getText(), 0, y - gc.getFontMetrics().getHeight() / 2, true);
         gc.setForeground(HeaderDialog.mix(foreground, background, 12));
         gc.drawLine(left, y, width, y);
         gc.setForeground(foreground);
      }

      this.paintDays(gc, axis, foreground, background);
      gc.setForeground(HeaderDialog.mix(foreground, background, 65));
      gc.drawLine(left, axis, width, axis);

      for (Mark mark : this.getMarks()) {
         this.paintMark(gc, mark, background);
      }
   }

   private void paintMark(GC gc, Mark mark, Color background) {
      boolean single = mark.copies().size() == 1;
      Kind kind = mark.copies().get(0).kind();
      int size = single ? MARK_SIZE : GROUP_SIZE;
      gc.setAntialias(SWT.ON);
      if (mark.copies().stream().anyMatch(this.selectedCopies::contains)) {
         Color selection = this.getDisplay().getSystemColor(SWT.COLOR_LIST_SELECTION);
         int ring = size + 7;
         gc.setBackground(HeaderDialog.mix(selection, background, 30));
         gc.fillOval(mark.x() - ring / 2, mark.y() - ring / 2, ring, ring);
         gc.setForeground(selection);
         gc.setLineWidth(2);
         gc.drawOval(mark.x() - ring / 2, mark.y() - ring / 2, ring - 1, ring - 1);
         gc.setLineWidth(1);
      }

      if (single) {
         drawMark(gc, kind, mark.x(), mark.y(), background);
      } else {
         String count = String.valueOf(mark.copies().size());
         Point extent = gc.textExtent(count);
         gc.setBackground(getColor(kind, background));
         gc.fillOval(mark.x() - size / 2, mark.y() - size / 2, size, size);
         gc.setForeground(background);
         gc.drawText(count, mark.x() - extent.x / 2, mark.y() - extent.y / 2, true);
      }

      gc.setAntialias(SWT.DEFAULT);
   }

   // The days, the weeks, the months or the years, whatever fits.
   private void paintDays(GC gc, int axis, Color foreground, Color background) {
      LocalDate first = this.getFirstDay();
      LocalDate end = this.getLastDay().plusDays(1);
      long days = Duration.between(first.atStartOfDay(), end.atStartOfDay()).toDays();
      DateTimeFormatter dayName = DateTimeFormatter.ofPattern("EEE dd/MM", SResources.getLocale());
      DateTimeFormatter monthName = DateTimeFormatter.ofPattern("LLL yyyy", SResources.getLocale());
      int textRight = 0;
      int topRight = 0;

      for (LocalDate day = first; !day.isAfter(end); day = day.plusDays(1)) {
         int x = this.getX(day.atStartOfDay());
         boolean isDay = days <= DAY_LABELS;
         boolean isTick = isDay || (days <= WEEK_LABELS ? day.getDayOfWeek() == DayOfWeek.MONDAY : day.getDayOfMonth() == 1 && (days <= MONTH_LABELS || day.getMonthValue() == 1));
         if (!isTick && !(days <= WEEK_LABELS && day.getDayOfMonth() == 1)) {
            continue;
         }

         if (isTick) {
            gc.setForeground(HeaderDialog.mix(foreground, background, 50));
            gc.drawLine(x, axis, x, axis + TICK);
         }

         gc.setForeground(HeaderDialog.mix(foreground, background, 70));
         if (isDay || days <= WEEK_LABELS && day.getDayOfMonth() == 1) {
            this.paintDivision(gc, x, axis, foreground, background);
         }

         if (!isDay && days <= WEEK_LABELS && day.getDayOfMonth() == 1 && x + 4 > topRight) {
            String text = monthName.format(day);
            if (x + 4 + gc.textExtent(text).x < this.getClientArea().width) {
               gc.drawText(text, x + 4, 0, true);
               topRight = x + 4 + gc.textExtent(text).x;
            }
         }

         if (isTick && day.isBefore(end)) {
            String text = isDay ? dayName.format(day) : days <= WEEK_LABELS ? DAY.format(day) : days <= MONTH_LABELS ? monthName.format(day) : String.valueOf(day.getYear());
            int textWidth = gc.textExtent(text).x;
            // The name of a day is between its two lines.
            int center = isDay ? (x + this.getX(day.plusDays(1).atStartOfDay())) / 2 : x;
            if (center - textWidth / 2 > textRight && center + textWidth / 2 < this.getClientArea().width) {
               gc.drawText(text, center - textWidth / 2, axis + TICK + 1, true);
               textRight = center + textWidth / 2 + 8;
            }
         }
      }
   }

   private void paintDivision(GC gc, int x, int axis, Color foreground, Color background) {
      Color textColor = gc.getForeground();
      gc.setForeground(HeaderDialog.mix(foreground, background, 25));
      gc.setLineStyle(SWT.LINE_DOT);
      gc.drawLine(x, 2, x, axis);
      gc.setLineStyle(SWT.LINE_SOLID);
      gc.setForeground(textColor);
   }
}

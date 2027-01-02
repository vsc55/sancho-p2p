package sancho.view.console;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import org.eclipse.jface.resource.FontDescriptor;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.graphics.TextLayout;
import org.eclipse.swt.graphics.TextStyle;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.ScrollBar;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.HeaderDialog;

/** The window over the line of the console, with the list of proposals or with the parameters of the command. It never takes the keyboard. */
class ProposalPopup {
   private static final int MAX_ROWS = 8;
   private static final int MARGIN = 10;
   private static final int ROW_PADDING = 8;
   private static final int GAP = 3;
   private static final String ELLIPSIS = "...";
   private final Text input;
   private final Consumer<CommandProposals.Proposal> onChosen;
   private final Color foreground;
   private final Color background;
   private final Color detailColor;
   private final Color matchColor;
   private final Color selectionColor;
   private final Color keysColor;
   private final Color lineColor;
   private final Font nameFont = PreferenceLoader.loadFont("consoleFontData");
   private final Font boldFont;
   private final Shell shell;
   private final Canvas list;
   private final Canvas keys;
   private final Canvas hint;
   private final TextLayout hintLayout;
   private final int rowHeight;
   private CommandProposals content;
   private int selection;
   private int nameWidth;

   ProposalPopup(Text input, Consumer<CommandProposals.Proposal> onChosen) {
      Display display = input.getDisplay();
      this.input = input;
      this.onChosen = onChosen;
      this.foreground = display.getSystemColor(SWT.COLOR_LIST_FOREGROUND);
      this.background = display.getSystemColor(SWT.COLOR_LIST_BACKGROUND);
      this.detailColor = HeaderDialog.mix(this.foreground, this.background, 64);
      this.matchColor = display.getSystemColor(SWT.COLOR_LINK_FOREGROUND);
      this.selectionColor = HeaderDialog.mix(display.getSystemColor(SWT.COLOR_LIST_SELECTION), this.background, 20);
      this.keysColor = HeaderDialog.mix(this.foreground, this.background, 6);
      this.lineColor = HeaderDialog.mix(this.foreground, this.background, 18);
      this.boldFont = FontDescriptor.createFrom(this.nameFont).setStyle(SWT.BOLD).createFont(display);
      this.shell = new Shell(input.getShell(), SWT.NO_TRIM | SWT.ON_TOP | SWT.NO_FOCUS);
      this.shell.setBackground(HeaderDialog.mix(this.foreground, this.background, 52));
      this.list = this.createCanvas(SWT.V_SCROLL, this::paintList);
      this.keys = this.createCanvas(SWT.NONE, this::paintKeys);
      this.hint = this.createCanvas(SWT.NONE, this::paintHint);
      this.hintLayout = new TextLayout(display);
      this.rowHeight = Math.max(this.getFontHeight(this.nameFont), this.getFontHeight(this.shell.getFont())) + ROW_PADDING;
      this.list.getVerticalBar().addListener(SWT.Selection, event -> this.list.redraw());
      this.list.addListener(SWT.MouseDown, event -> this.select(this.getRow(event.y)));
      this.list.addListener(SWT.MouseUp, event -> {
         int row = this.getRow(event.y);
         if (event.button == 1 && row == this.selection && event.x < this.list.getClientArea().width) {
            this.onChosen.accept(this.getSelection());
         }
      });
      this.shell.addListener(SWT.Dispose, event -> {
         this.hintLayout.dispose();
         this.boldFont.dispose();
      });
   }

   private Canvas createCanvas(int style, Consumer<GC> painter) {
      Canvas canvas = new Canvas(this.shell, style | SWT.DOUBLE_BUFFERED | SWT.NO_FOCUS);
      canvas.setBackground(this.background);
      canvas.addListener(SWT.Paint, event -> painter.accept(event.gc));
      return canvas;
   }

   private int getFontHeight(Font font) {
      GC gc = new GC(this.shell);
      gc.setFont(font);
      int height = gc.getFontMetrics().getHeight();
      gc.dispose();
      return height;
   }

   boolean isVisible() {
      return !this.shell.isDisposed() && this.shell.isVisible();
   }

   boolean isActive() {
      return !this.shell.isDisposed() && this.shell.getDisplay().getActiveShell() == this.shell;
   }

   boolean hasList() {
      return this.isVisible() && !this.content.proposals().isEmpty();
   }

   void hide() {
      if (!this.shell.isDisposed()) {
         this.shell.setVisible(false);
      }
   }

   void dispose() {
      this.shell.dispose();
   }

   CommandProposals.Proposal getSelection() {
      return this.content.proposals().get(this.selection);
   }

   void show(CommandProposals newContent) {
      this.content = newContent;
      this.selection = 0;
      Rectangle line = this.input.getDisplay().map(this.input.getParent(), null, this.input.getBounds());
      Rectangle screen = this.input.getMonitor().getClientArea();
      int width = line.width - 2;
      int above = line.y - screen.y;
      int below = screen.y + screen.height - line.y - line.height;
      int height = newContent.proposals().isEmpty() ? this.layoutHint(width) : this.layoutList(width, Math.max(above, below) - GAP - 2);
      int top = above >= height + GAP + 2 || above >= below ? line.y - GAP - height - 2 : line.y + line.height + GAP;
      this.shell.setBounds(line.x, top, line.width, height + 2);
      this.list.redraw();
      this.keys.redraw();
      this.hint.redraw();
      if (!this.shell.isVisible()) {
         this.shell.setVisible(true);
         // In Linux, a hidden window can have an old position, and then it was not moved.
         this.shell.setLocation(line.x, top);
      }
   }

   private int layoutList(int width, int space) {
      List<CommandProposals.Proposal> proposals = this.content.proposals();
      int keysHeight = this.rowHeight + 2;
      int rows = Math.max(1, Math.min(Math.min(proposals.size(), MAX_ROWS), (space - keysHeight) / this.rowHeight));
      int listHeight = rows * this.rowHeight;
      ScrollBar bar = this.list.getVerticalBar();
      bar.setVisible(proposals.size() > rows);
      bar.setValues(0, 0, proposals.size(), rows, 1, rows);
      GC gc = new GC(this.list);
      gc.setFont(this.boldFont);
      int widest = proposals.stream().mapToInt(proposal -> gc.textExtent(toText(proposal)).x).max().orElse(0);
      gc.dispose();
      this.nameWidth = Math.min(widest + 2 * MARGIN, width * 55 / 100);
      this.list.setBounds(1, 1, width, listHeight);
      this.keys.setBounds(1, 1 + listHeight, width, keysHeight);
      this.setVisible(true);
      return listHeight + keysHeight;
   }

   private int layoutHint(int width) {
      CommandProposals.Hint parameters = this.content.hint();
      StringBuilder text = new StringBuilder(parameters.command());
      List<Integer> starts = new ArrayList<>();
      for (String parameter : parameters.parameters()) {
         starts.add(text.length() + 1);
         text.append(' ').append(parameter);
      }

      int end = text.length();
      int start = starts.get(parameters.current());
      this.hintLayout.setText(text + "    " + parameters.description());
      this.hintLayout.setFont(this.shell.getFont());
      this.hintLayout.setWidth(Math.max(1, width - 2 * MARGIN));
      this.hintLayout.setStyle(new TextStyle(this.nameFont, this.foreground, null), 0, parameters.command().length());
      this.hintLayout.setStyle(new TextStyle(this.nameFont, this.detailColor, null), parameters.command().length(), end);
      this.hintLayout.setStyle(new TextStyle(this.boldFont, this.matchColor, null), start, start + parameters.parameters().get(parameters.current()).length() - 1);
      int height = this.hintLayout.getBounds().height + ROW_PADDING;
      this.hint.setBounds(1, 1, width, height);
      this.setVisible(false);
      return height;
   }

   private void setVisible(boolean showList) {
      this.list.setVisible(showList);
      this.keys.setVisible(showList);
      this.hint.setVisible(!showList);
   }

   // After the last one comes the first one.
   void move(int step) {
      int count = this.content.proposals().size();
      this.select((this.selection + step + count) % count);
   }

   private void select(int row) {
      if (row < 0 || row >= this.content.proposals().size()) {
         return;
      }

      this.selection = row;
      ScrollBar bar = this.list.getVerticalBar();
      int top = bar.getSelection();
      if (row < top) {
         bar.setSelection(row);
      } else if (row >= top + bar.getThumb()) {
         bar.setSelection(row - bar.getThumb() + 1);
      }

      this.list.redraw();
   }

   private int getTopRow() {
      ScrollBar bar = this.list.getVerticalBar();
      return bar.getMaximum() > bar.getThumb() ? bar.getSelection() : 0;
   }

   private int getRow(int y) {
      return this.getTopRow() + y / this.rowHeight;
   }

   private static String toText(CommandProposals.Proposal proposal) {
      return proposal.detail().isEmpty() ? proposal.name() : proposal.name() + " " + proposal.detail();
   }

   private void paintList(GC gc) {
      if (this.content == null) {
         return;
      }

      Rectangle area = this.list.getClientArea();
      List<CommandProposals.Proposal> proposals = this.content.proposals();
      for (int row = this.getTopRow(), y = 0; row < proposals.size() && y < area.height; row++, y += this.rowHeight) {
         CommandProposals.Proposal proposal = proposals.get(row);
         if (row == this.selection) {
            gc.setBackground(this.selectionColor);
            gc.fillRectangle(0, y, area.width, this.rowHeight);
         }

         int right = this.nameWidth - MARGIN;
         String name = proposal.name();
         int match = name.toLowerCase(Locale.ROOT).indexOf(this.content.word().toLowerCase(Locale.ROOT));
         int matchEnd = match + this.content.word().length();
         int x = this.draw(gc, name.substring(0, match), this.nameFont, this.foreground, MARGIN, y, right);
         x = this.draw(gc, name.substring(match, matchEnd), this.boldFont, this.matchColor, x, y, right);
         x = this.draw(gc, name.substring(matchEnd), this.nameFont, this.foreground, x, y, right);
         this.draw(gc, proposal.detail().isEmpty() ? "" : " " + proposal.detail(), this.nameFont, this.detailColor, x, y, right);
         this.draw(gc, proposal.summary(), this.shell.getFont(), this.foreground, this.nameWidth + MARGIN, y, area.width - MARGIN);
      }
   }

   // Returns where the text ends. One that does not fit is cut.
   private int draw(GC gc, String text, Font font, Color color, int x, int y, int right) {
      if (text.isEmpty() || x >= right) {
         return x;
      }

      gc.setFont(font);
      gc.setForeground(color);
      String shown = text;
      Point size = gc.textExtent(shown);
      if (x + size.x > right) {
         int length = text.length();
         while (length > 0 && x + gc.textExtent(text.substring(0, length) + ELLIPSIS).x > right) {
            length--;
         }

         shown = text.substring(0, length) + ELLIPSIS;
      }

      gc.drawText(shown, x, y + (this.rowHeight - size.y) / 2, SWT.DRAW_TRANSPARENT);
      return shown.equals(text) ? x + size.x : right;
   }

   private void paintKeys(GC gc) {
      if (this.content == null) {
         return;
      }

      Rectangle area = this.keys.getClientArea();
      gc.setBackground(this.keysColor);
      gc.fillRectangle(area);
      gc.setForeground(this.lineColor);
      gc.drawLine(0, 0, area.width, 0);
      int x = this.paintKey(gc, area, MARGIN, "Tab", "console.complete");
      x = this.paintKey(gc, area, x, "\u2191 \u2193", "console.choose");
      x = this.paintKey(gc, area, x, "Esc", "console.closeList");
      String count = HeaderDialog.format(
         this.content.areOptions() ? "console.optionCount" : "console.commandCount", String.valueOf(this.content.proposals().size())
      );
      Point size = gc.textExtent(count);
      if (x + size.x + MARGIN <= area.width) {
         gc.drawText(count, area.width - MARGIN - size.x, (area.height - size.y) / 2, SWT.DRAW_TRANSPARENT);
      }
   }

   private int paintKey(GC gc, Rectangle area, int x, String key, String labelKey) {
      String label = SResources.getString(labelKey);
      Point keySize = gc.textExtent(key);
      Point labelSize = gc.textExtent(label);
      int keyWidth = keySize.x + 10;
      int end = x + keyWidth + 6 + labelSize.x;
      if (end > area.width) {
         return end;
      }

      int top = (area.height - keySize.y) / 2;
      gc.setBackground(this.background);
      gc.fillRectangle(x, top - 1, keyWidth, keySize.y + 2);
      gc.setForeground(this.lineColor);
      gc.drawRectangle(x, top - 1, keyWidth, keySize.y + 2);
      gc.setForeground(this.foreground);
      gc.drawText(key, x + 5, top, SWT.DRAW_TRANSPARENT);
      gc.setForeground(this.detailColor);
      gc.drawText(label, x + keyWidth + 6, top, SWT.DRAW_TRANSPARENT);
      return end + 16;
   }

   private void paintHint(GC gc) {
      if (this.content != null && this.content.hint() != null) {
         this.hintLayout.draw(gc, MARGIN, ROW_PADDING / 2);
      }
   }
}

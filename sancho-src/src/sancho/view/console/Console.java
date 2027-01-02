package sancho.view.console;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.StyleRange;
import org.eclipse.swt.custom.StyledText;
import org.eclipse.swt.events.KeyAdapter;
import org.eclipse.swt.events.KeyEvent;
import org.eclipse.swt.events.MouseAdapter;
import org.eclipse.swt.events.MouseEvent;
import org.eclipse.swt.events.MouseMoveListener;
import org.eclipse.swt.events.MouseTrackAdapter;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.graphics.Cursor;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Menu;
import org.eclipse.swt.widgets.MenuItem;
import org.eclipse.swt.widgets.Text;
import sancho.core.Sancho;
import sancho.view.MainWindow;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.utility.dialogs.HeaderDialog;
import sancho.view.utility.SResources;
import sancho.view.utility.WebLauncher;
import sancho.view.utility.WidgetFactory;

public class Console {
   private final ConsoleBuffer buffer;
   protected Composite composite;
   protected StyledText infoDisplay;
   protected Text input;
   protected Cursor handCursor;
   protected boolean usingHand;

   public Console(Composite parent, int style) {
      this(parent, style, new ConsoleBuffer());
   }

   // Consoles with the same buffer have the same text.
   public Console(Composite parent, int style, ConsoleBuffer buffer) {
      this.buffer = buffer;
      this.createContents(parent, style);
      buffer.addView(this.infoDisplay);
      this.handCursor = new Cursor(this.infoDisplay.getDisplay(), 21);
      // Shows the hand cursor while the pointer hovers over an underlined URL.
      this.infoDisplay.addMouseMoveListener(new MouseMoveListener() {
         public void mouseMove(MouseEvent event) {
            StyledText styledText = (StyledText)event.widget;

            try {
               int offset = styledText.getOffsetAtLocation(new Point(event.x, event.y));
               StyleRange styleRange = styledText.getStyleRangeAtOffset(offset);
               if (styleRange == null || !styleRange.underline) {
                  disableHand();
               } else if (!usingHand) {
                  styledText.setCursor(handCursor);
                  usingHand = true;
               }
            } catch (IllegalArgumentException illegalArgument) {
               disableHand();
            }
         }
      });
      // Clears the hand cursor once the pointer leaves the display.
      this.infoDisplay.addMouseTrackListener(new MouseTrackAdapter() {
         public void mouseExit(MouseEvent event) {
            disableHand();
         }
      });
      // Opens the URL under the pointer on a stationary left click.
      this.infoDisplay.addMouseListener(new MouseAdapter() {
         int x;
         int y;

         public void mouseDown(MouseEvent event) {
            this.x = event.x;
            this.y = event.y;
         }

         public void mouseUp(MouseEvent event) {
            if (event.x == this.x) {
               if (event.y == this.y) {
                  if (event.button == 1) {
                     StyledText styledText = (StyledText)event.widget;
                     int offset = -1;

                     try {
                        offset = styledText.getOffsetAtLocation(new Point(event.x, event.y));
                        int line = styledText.getLineAtOffset(offset);
                        String lineText = styledText.getContent().getLine(line);
                        int lineOffset = styledText.getOffsetAtLine(line);
                        StyleRange[] styleRanges = styledText.getStyleRanges(lineOffset, lineText.length());
                        if (styleRanges != null) {
                           for (int i = 0; i < styleRanges.length; i++) {
                              if (styleRanges[i].underline) {
                                 int start = styleRanges[i].start;
                                 int end = start + styleRanges[i].length;
                                 if (offset >= start && offset <= end) {
                                    String url = styledText.getTextRange(start, styleRanges[i].length);
                                    if (!url.toLowerCase().startsWith("http://")) {
                                       url = "http://" + url;
                                    }

                                    WebLauncher.openLink(url);
                                 }
                              }
                           }
                        }
                     } catch (IllegalArgumentException illegalArgument) {
                     } catch (Exception exception) {
                     }
                  }
               }
            }
         }
      });
   }

   protected void disableHand() {
      if (this.usingHand) {
         this.infoDisplay.setCursor(null);
         this.usingHand = false;
      }
   }

   public void addMenuItem(Menu menu, String labelKey, String imageKey, SelectionAdapter listener) {
      MenuItem menuItem = new MenuItem(menu, 8);
      menuItem.setText(SResources.getString(labelKey));
      menuItem.setImage(SResources.getImage(imageKey));
      menuItem.addSelectionListener(listener);
   }

   public void append(String text) {
      this.buffer.append(text);
   }

   public void appendInput() {
      this.prefixAppend();
      this.buffer.appendInput(this.input.getText(), this.infoDisplay);
   }

   protected void createContents(Composite parent, int style) {
      this.composite = new Composite(parent, 0);
      this.composite.setLayout(WidgetFactory.createGridLayout(1, 0, 0, 0, 0, false));
      this.infoDisplay = new StyledText(this.composite, style | 2 | 256 | 512 | 8);
      this.infoDisplay.setLayoutData(new GridData(1808));
      this.infoDisplay.setIndent(2);
      // Ctrl+F opens the incremental find dialog for the output area.
      this.infoDisplay.addKeyListener(new KeyAdapter() {
         public void keyPressed(KeyEvent event) {
            if (event.stateMask == SWT.MOD1 && event.character == 6) {
               new FindDialog().open();
            }
         }
      });
      Menu menu = new Menu(this.infoDisplay);
      this.addMenuItem(menu, "mi.copy", "copy", new SelectionAdapter() {
         public void widgetSelected(SelectionEvent event) {
            MainWindow.copyToClipboard(infoDisplay.getSelectionText());
         }
      });
      this.addMenuItem(menu, "mi.selectAll", "select-all", new SelectionAdapter() {
         public void widgetSelected(SelectionEvent event) {
            infoDisplay.selectAll();
         }
      });
      this.addMenuItem(menu, "mi.clear", "clear", new SelectionAdapter() {
         public void widgetSelected(SelectionEvent event) {
            buffer.clear();
         }
      });
      this.addMenuItem(menu, "l.find", "search_small", new SelectionAdapter() {
         public void widgetSelected(SelectionEvent event) {
            new FindDialog().open();
         }
      });
      this.infoDisplay.setMenu(menu);
      this.input = new Text(this.composite, 2052);
      this.input.setLayoutData(new GridData(768));
      // Input line: history navigation, find/clear shortcuts, paging and submit.
      this.input.addKeyListener(new KeyAdapter() {
         public void keyPressed(KeyEvent event) {
            if (useKey(event)) {
               return;
            }

            int pageSize = infoDisplay.getClientArea().height / infoDisplay.getLineHeight();
            if ((event.stateMask & SWT.MOD1) != 0 && event.keyCode == 102) {
               new FindDialog().open();
            } else if ((event.stateMask & SWT.MOD1) != 0 && event.keyCode == 108) {
               buffer.clear();
            } else {
               switch (event.keyCode) {
                  case 13:
                  case 16777296:
                     appendInput();
                     sendMessage();
                     buffer.addCommand(input.getText());
                     setInput("");
                     break;
                  case 27:
                     setInput("");
                     break;
                  case 16777217:
                     showCommand(buffer.getPreviousCommand());
                     event.doit = false;
                     break;
                  case 16777218:
                     showCommand(buffer.getNextCommand());
                     break;
                  case 16777221:
                     if (infoDisplay.getTopIndex() > pageSize) {
                        infoDisplay.setTopIndex(infoDisplay.getTopIndex() - pageSize);
                     } else {
                        infoDisplay.setTopIndex(0);
                     }
                     break;
                  case 16777222:
                     infoDisplay.setTopIndex(infoDisplay.getTopIndex() + pageSize);
               }
            }
         }
      });
      this.updateDisplay();
   }

   private void showCommand(String command) {
      if (command != null) {
         this.setInput(command);
      }
   }

   protected void setInput(String text) {
      this.input.setText(text);
      this.input.setSelection(text.length());
   }

   // Before the keys of every console. True if it was for something else.
   protected boolean useKey(KeyEvent event) {
      return false;
   }

   public void dispose() {
      this.input.dispose();
      this.infoDisplay.dispose();
      this.composite.dispose();
      // handCursor was created in the constructor but never disposed, leaking one
      // OS cursor handle per Console instance (status/message/IRC/exec consoles).
      if (this.handCursor != null && !this.handCursor.isDisposed()) {
         this.handCursor.dispose();
      }
   }

   public boolean isDisposed() {
      return this.infoDisplay == null || this.infoDisplay.isDisposed();
   }

   public Composite getComposite() {
      return this.composite;
   }

   public String getLineDelimiter() {
      return this.infoDisplay.getLineDelimiter();
   }

   public void prefixAppend() {
   }

   public void sendMessage() {
      Sancho.send((short)29, this.input.getText());
   }

   public void setFocus() {
      this.input.setFocus();
   }

   public void setActive() {
      this.input.setEnabled(true);
      this.infoDisplay.setEnabled(true);
   }

   public void setInactive() {
      this.input.setEnabled(false);
      this.infoDisplay.setEnabled(false);
   }

   public void updateDisplay() {
      this.infoDisplay.setFont(PreferenceLoader.loadFont("consoleFontData"));
      this.input.setFont(PreferenceLoader.loadFont("consoleFontData"));
      this.infoDisplay.setBackground(PreferenceLoader.loadColor("consoleBackground"));
      this.infoDisplay.setForeground(PreferenceLoader.loadColor("consoleForeground"));
      this.input.setBackground(PreferenceLoader.loadColor("consoleInputBackground"));
      this.input.setForeground(PreferenceLoader.loadColor("consoleInputForeground"));
   }

   // Modal dialog that incrementally searches the console output text.
   private class FindDialog extends HeaderDialog {
      Text text;
      Label infoLabel;
      String lastFind;
      int lastPos;

      public FindDialog() {
         super(infoDisplay.getShell(), SResources.getString("l.find"));
         this.lastFind = "";
      }

      // Its only button is next to the text, and Escape closes the window.
      protected Control createButtonBar(Composite parent) {
         return null;
      }

      protected Control createDialogArea(Composite parent) {
         Composite composite = (Composite)super.createDialogArea(parent);
         this.text = new Text(composite, SWT.BORDER);
         GridData gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
         gridData.widthHint = this.convertWidthInCharsToPixels(45);
         this.text.setLayoutData(gridData);
         Button nextButton = new Button(composite, SWT.PUSH);
         nextButton.setText(SResources.getString("b.next"));
         nextButton.addListener(SWT.Selection, event -> this.find());
         this.getShell().setDefaultButton(nextButton);
         this.infoLabel = this.createWrappedLabel(composite, "", 45, 2);
         this.infoLabel.setForeground(Tone.WARNING.getColor(composite.getBackground()));
         return composite;
      }

      protected void find() {
         if (this.text.getText().length() > 0) {
            String searchText = this.text.getText().toLowerCase();
            if (!this.lastFind.equals(searchText)) {
               this.lastPos = 0;
            }

            this.lastFind = searchText;
            String content = infoDisplay.getText().toLowerCase();
            int index = content.indexOf(searchText, this.lastPos);
            if (index != -1) {
               this.lastPos = index + 1;
               infoDisplay.setSelection(index, index + searchText.length());
               this.infoLabel.setText("");
            } else {
               this.infoLabel.setText(SResources.getString("l.stringNotFound"));
               this.lastPos = 0;
            }

            this.text.setFocus();
         }
      }
   }
}

package sancho.view.preferences;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.swt.SWT;
import org.eclipse.swt.accessibility.AccessibleAdapter;
import org.eclipse.swt.accessibility.AccessibleEvent;
import org.eclipse.swt.events.FocusListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.RowLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.Label;
import sancho.model.mldonkey.Option;
import sancho.view.status.StatusTile;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.HeaderDialog;

/**
 * The networks of the core, each one with what it is for. The parts of Donkey are below it, and can only be changed while
 * it is on. The networks that the core does not include are at the end.
 */
class NetworkList {
   private static final int ICON_SIZE = 20;
   private static final int MARGIN = 14;
   private static final int PARTS_INDENT = 40;
   private static final RGB UNKNOWN_COLOR = new RGB(117, 117, 117);
   private final MLDonkeyPreferencePage page;
   private final PreferenceTab tab;
   private final Composite content;
   private final Color background;
   private final Color foreground;
   private final Color grayColor;
   private final Color disabledColor;

   NetworkList(MLDonkeyPreferencePage page, PreferenceTab tab) {
      this.page = page;
      this.tab = tab;
      this.content = tab.getContent();
      this.background = this.content.getDisplay().getSystemColor(SWT.COLOR_LIST_BACKGROUND);
      this.foreground = this.content.getDisplay().getSystemColor(SWT.COLOR_LIST_FOREGROUND);
      this.grayColor = HeaderDialog.mix(this.foreground, this.background, 70);
      this.disabledColor = HeaderDialog.mix(this.foreground, this.background, 55);
   }

   void create(List<Option> options) {
      List<Option> networks = new ArrayList<>();
      List<Option> parts = new ArrayList<>();
      List<Option> missing = new ArrayList<>();
      boolean hasDonkey = options.stream().anyMatch(option -> NetworkOption.find(option.getName()) == NetworkOption.DONKEY);

      for (Option option : options) {
         NetworkOption networkOption = NetworkOption.find(option.getName());
         if (this.page.isMissingNetwork(option)) {
            missing.add(option);
         } else if (hasDonkey && networkOption != null && networkOption.isPartOfDonkey()) {
            parts.add(option);
         } else {
            networks.add(option);
         }
      }

      Comparator<Option> byTitle = Comparator.comparing(option -> NetworkOption.getTitle(option.getName()), String.CASE_INSENSITIVE_ORDER);
      networks.sort(byTitle);
      missing.sort(byTitle);
      // The servers first: they are what most people use.
      parts.sort(Comparator.comparing(option -> NetworkOption.find(option.getName())));
      if (!networks.isEmpty()) {
         this.createNetworks(networks, parts);
      }

      if (!missing.isEmpty()) {
         this.createMissing(missing);
      }
   }

   private void createNetworks(List<Option> networks, List<Option> parts) {
      Composite list = new Composite(this.content, SWT.NONE);
      list.setLayout(WidgetFactory.createGridLayout(1, 1, 4, 0, 0, false));
      list.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, PreferenceTab.COLUMNS, 1));
      list.setBackground(this.background);
      StatusTile.addBorder(list, HeaderDialog.mix(this.foreground, this.background, 25));

      for (Option option : networks) {
         if (list.getChildren().length > 0) {
            this.createSeparator(list);
         }

         Row row = new Row(list, option);
         if (!parts.isEmpty() && NetworkOption.find(option.getName()) == NetworkOption.DONKEY) {
            this.createParts(list, row, parts);
         }
      }
   }

   private void createSeparator(Composite list) {
      Composite separator = new Composite(list, SWT.NO_FOCUS);
      separator.setBackground(HeaderDialog.mix(this.foreground, this.background, 11));
      GridData gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
      gridData.heightHint = 1;
      separator.setLayoutData(gridData);
   }

   private void createParts(Composite list, Row donkeyRow, List<Option> parts) {
      Color panelBackground = HeaderDialog.mix(this.foreground, this.background, 4);
      Composite panel = new Composite(list, SWT.NONE);
      panel.setLayout(WidgetFactory.createGridLayout(1, 2, 2, 0, 0, false));
      panel.setBackground(panelBackground);
      GridData gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
      gridData.horizontalIndent = PARTS_INDENT;
      panel.setLayoutData(gridData);
      panel.addPaintListener(event -> {
         event.gc.setBackground(donkeyRow.isOn() ? donkeyRow.color : this.disabledColor);
         event.gc.fillRectangle(0, 0, 2, panel.getSize().y);
      });

      Composite notice = this.createNotice(panel);
      List<Row> rows = parts.stream().map(option -> new Row(panel, option)).toList();
      // The space below the panel.
      Composite space = new Composite(list, SWT.NO_FOCUS);
      space.setBackground(this.background);
      GridData spaceData = new GridData();
      spaceData.heightHint = 8;
      space.setLayoutData(spaceData);

      donkeyRow.field.whenChanged(on -> {
         rows.forEach(row -> row.setEnabled(on));
         boolean showNotice = !on && donkeyRow.field.isAvailable();
         ((GridData)notice.getLayoutData()).exclude = !showNotice;
         notice.setVisible(showNotice);
         panel.redraw();
         this.tab.updateSize();
      });
   }

   private Composite createNotice(Composite panel) {
      Color amber = HeaderDialog.Tone.WARNING.getColor(this.background);
      Composite notice = new Composite(panel, SWT.NONE);
      notice.setLayout(WidgetFactory.createGridLayout(2, MARGIN, 4, 8, 0, false));
      notice.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      notice.setBackground(panel.getBackground());
      notice.setBackgroundMode(SWT.INHERIT_FORCE);
      DialogIcon.INFO.createCanvas(notice, 16, amber);
      Label label = new Label(notice, SWT.NONE);
      label.setText(HeaderDialog.escape(SResources.getString("p.network.needsDonkey")));
      label.setForeground(amber);
      return notice;
   }

   private void createMissing(List<Option> options) {
      this.tab.addGroup("p.network.missing", false);
      Composite line = new Composite(this.content, SWT.NONE);
      RowLayout layout = new RowLayout(SWT.HORIZONTAL);
      layout.center = true;
      layout.spacing = 24;
      layout.marginLeft = 0;
      line.setLayout(layout);
      line.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, PreferenceTab.COLUMNS, 1));
      Color gray = this.tab.getNoteColor();

      for (Option option : options) {
         NetworkOption networkOption = NetworkOption.find(option.getName());
         Composite cell = new Composite(line, SWT.NONE);
         cell.setLayout(WidgetFactory.createGridLayout(2, 0, 0, 6, 0, false));
         (networkOption == null ? DialogIcon.GLOBE : networkOption.getIcon()).createCanvas(cell, 16, gray);
         Label label = new Label(cell, SWT.NONE);
         label.setText(HeaderDialog.escape(NetworkOption.getTitle(option.getName())));
         label.setForeground(gray);
         label.setToolTipText(MLDonkeyPreferencePage.getNetworkToolTip(option));
      }
   }

   /** A network, with its check, its icon and what it is for. A click on any part of it changes the check. */
   private class Row {
      private final Composite composite;
      private final Button button;
      private final Canvas iconCanvas;
      private final Label titleLabel;
      private final Label descriptionLabel;
      private final PreferenceField.Check field;
      private final Color color;
      private boolean enabled = true;

      Row(Composite parent, Option option) {
         NetworkOption networkOption = NetworkOption.find(option.getName());
         String title = NetworkOption.getTitle(option.getName());
         this.color = new Color(networkOption == null ? UNKNOWN_COLOR : networkOption.getColor());
         this.composite = new Composite(parent, SWT.NONE);
         this.composite.setLayout(WidgetFactory.createGridLayout(3, MARGIN, 6, 12, 1, false));
         this.composite.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
         this.composite.setBackground(parent.getBackground());
         this.composite.setBackgroundMode(SWT.INHERIT_FORCE);

         this.button = new Button(this.composite, SWT.CHECK);
         this.button.setLayoutData(new GridData(SWT.BEGINNING, SWT.CENTER, false, false, 1, 2));
         this.button.getAccessible().addAccessibleListener(new AccessibleAdapter() {
            public void getName(AccessibleEvent event) {
               event.result = title;
            }
         });
         // The check has no text, so the focus is shown around the row.
         this.button.addFocusListener(FocusListener.focusGainedAdapter(event -> this.composite.redraw()));
         this.button.addFocusListener(FocusListener.focusLostAdapter(event -> this.composite.redraw()));
         this.composite.addPaintListener(event -> {
            if (this.button.isFocusControl()) {
               Point size = this.composite.getSize();
               event.gc.drawFocus(3, 1, size.x - 6, size.y - 2);
            }
         });

         this.iconCanvas = new Canvas(this.composite, SWT.NO_FOCUS | SWT.DOUBLE_BUFFERED);
         GridData iconData = new GridData(SWT.BEGINNING, SWT.CENTER, false, false, 1, 2);
         iconData.widthHint = ICON_SIZE;
         iconData.heightHint = ICON_SIZE;
         this.iconCanvas.setLayoutData(iconData);
         DialogIcon icon = networkOption == null ? DialogIcon.GLOBE : networkOption.getIcon();
         this.iconCanvas.addPaintListener(event -> icon.draw(event.gc, 0, 0, ICON_SIZE, this.enabled ? this.color : NetworkList.this.disabledColor, 2));

         this.titleLabel = new Label(this.composite, SWT.NONE);
         this.titleLabel.setText(HeaderDialog.escape(title));
         this.titleLabel.setFont(JFaceResources.getFontRegistry().getBold(JFaceResources.DIALOG_FONT));
         this.titleLabel.setLayoutData(new GridData(SWT.FILL, SWT.END, true, true));
         this.descriptionLabel = new Label(this.composite, SWT.NONE);
         String unavailableKey = NetworkList.this.page.getUnavailableKey(option);
         String description = unavailableKey != null ? SResources.getString(unavailableKey) : networkOption == null ? "" : networkOption.getDescription();
         this.descriptionLabel.setText(HeaderDialog.escape(description));
         this.descriptionLabel.setLayoutData(new GridData(SWT.FILL, SWT.BEGINNING, true, true));
         ((GridData)this.descriptionLabel.getLayoutData()).exclude = description.isEmpty();
         if (description.isEmpty()) {
            ((GridData)this.titleLabel.getLayoutData()).verticalSpan = 2;
            ((GridData)this.titleLabel.getLayoutData()).verticalAlignment = SWT.CENTER;
         }

         String toolTip = MLDonkeyPreferencePage.getNetworkToolTip(option);
         this.composite.setToolTipText(toolTip);
         for (Control control : this.composite.getChildren()) {
            control.setToolTipText(toolTip);
            if (control != this.button) {
               control.addListener(SWT.MouseUp, this::click);
            }
         }

         this.composite.addListener(SWT.MouseUp, this::click);
         this.field = NetworkList.this.tab.add(new PreferenceField.Check(NetworkList.this.tab.getStore(), option.getName(), this.button));
         NetworkList.this.page.prepareField(option, this.field);
         this.setEnabled(true);
      }

      private void click(Event event) {
         if (event.button == 1 && this.enabled) {
            this.button.setFocus();
            this.button.setSelection(!this.button.getSelection());
            this.button.notifyListeners(SWT.Selection, new Event());
         }
      }

      boolean isOn() {
         return this.button.getSelection();
      }

      // One that the core cannot use is never enabled.
      void setEnabled(boolean wanted) {
         this.enabled = wanted && this.field.isAvailable();
         this.field.setEnabled(this.enabled);
         this.titleLabel.setForeground(this.enabled ? NetworkList.this.foreground : NetworkList.this.disabledColor);
         this.descriptionLabel.setForeground(this.enabled ? NetworkList.this.grayColor : NetworkList.this.disabledColor);
         this.iconCanvas.redraw();
      }
   }
}

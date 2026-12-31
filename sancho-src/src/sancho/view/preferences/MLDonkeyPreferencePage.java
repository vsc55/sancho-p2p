package sancho.view.preferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import org.eclipse.jface.preference.PreferenceStore;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;
import sancho.model.mldonkey.Option;
import sancho.model.mldonkey.OptionCollection;
import sancho.model.mldonkey.enums.EnumTagType;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.HeaderDialog;

/** The options of the core of a section or a network, or all of them with a filter. */
class MLDonkeyPreferencePage extends CPreferencePage {
   private static final int FILTER_DELAY = 250;
   private static final String MAIN_SECTION = "Main";
   private static final String NETWORKS_SECTION = "Networks";
   private static final String OTHER_SECTION = "Other";
   private static final Map<String, DialogIcon> SECTION_ICONS = Map.ofEntries(
      Map.entry("bandwidth", DialogIcon.SPEED),
      Map.entry("debug", DialogIcon.BUG),
      Map.entry("download", DialogIcon.DOWNLOAD),
      Map.entry("html mods", DialogIcon.CODE),
      Map.entry("interfaces", DialogIcon.CLIENT),
      Map.entry("mail", DialogIcon.MAIL),
      Map.entry("network config", DialogIcon.PLUG),
      Map.entry("networks", DialogIcon.GLOBE),
      Map.entry("paths", DialogIcon.FOLDER),
      Map.entry("security", DialogIcon.SHIELD),
      Map.entry("startup", DialogIcon.POWER)
   );
   private static final Map<String, DialogIcon> NETWORK_ICONS = Map.of(
      "bittorrent", DialogIcon.TORRENT,
      "directconnect", DialogIcon.DIRECT_CONNECT,
      "donkey", DialogIcon.DONKEY,
      "fasttrack", DialogIcon.LIGHTNING,
      "filetp", DialogIcon.FILE_DOWNLOAD,
      "g2", DialogIcon.TRIANGLE_NODES,
      "gnutella", DialogIcon.NODES,
      "opennap", DialogIcon.MUSIC,
      "soulseek", DialogIcon.HEADPHONES
   );
   private final List<Option> options = new ArrayList<>();
   // The changes of the options that the filter hides.
   private final Map<String, Object> hiddenChanges = new HashMap<>();
   private final boolean canFilter;
   private Composite area;
   private Text filterText;
   private Button changedButton;

   private MLDonkeyPreferencePage(DialogIcon icon, String title, PreferenceStore store, boolean canFilter) {
      super(icon, title, SResources.getString("p.info.core"), store);
      this.canFilter = canFilter;
   }

   // The page of the core, with the others below it. The core gives each option a section, or the network it is for.
   static CPreferencePage createPages(OptionCollection optionCollection) {
      MLDonkeyPreferenceStore store = new MLDonkeyPreferenceStore();
      store.setInput(optionCollection);
      Map<String, MLDonkeyPreferencePage> sections = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
      Map<String, MLDonkeyPreferencePage> networks = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
      MLDonkeyPreferencePage corePage = new MLDonkeyPreferencePage(DialogIcon.SERVER, SResources.getString("p.node.section.prefix"), store, false);
      MLDonkeyPreferencePage advancedPage = new MLDonkeyPreferencePage(DialogIcon.SLIDERS, SResources.getString("l.advanced"), store, false);
      MLDonkeyPreferencePage allPage = new MLDonkeyPreferencePage(DialogIcon.LIST, SResources.getString("p.node.all"), store, true);

      for (Object name : new ArrayList<Object>(optionCollection.keySet())) {
         Option option = (Option)optionCollection.get(name);
         String section = option.getSection();
         String plugin = option.getPlugin();
         MLDonkeyPreferencePage page;
         if (section != null && !section.equalsIgnoreCase(OTHER_SECTION)) {
            page = section.equalsIgnoreCase(MAIN_SECTION)
               ? corePage
               : sections.computeIfAbsent(section, key -> createSection(key, store));
         } else if (section == null && plugin != null) {
            page = networks.computeIfAbsent(plugin, key -> createNetwork(key, store));
         } else {
            page = advancedPage;
         }

         page.options.add(option);
         allPage.options.add(option);
      }

      if (!networks.isEmpty()) {
         MLDonkeyPreferencePage networksPage = sections.computeIfAbsent(NETWORKS_SECTION, key -> createSection(key, store));
         networks.values().forEach(networksPage::addChild);
      }

      sections.values().forEach(corePage::addChild);
      if (!advancedPage.options.isEmpty()) {
         corePage.addChild(advancedPage);
      }

      corePage.addChild(allPage);
      return corePage;
   }

   private static MLDonkeyPreferencePage createSection(String section, PreferenceStore store) {
      DialogIcon icon = SECTION_ICONS.getOrDefault(section.toLowerCase(), DialogIcon.GEAR);
      return new MLDonkeyPreferencePage(icon, getSectionTitle(section), store, false);
   }

   private static MLDonkeyPreferencePage createNetwork(String network, PreferenceStore store) {
      DialogIcon icon = NETWORK_ICONS.getOrDefault(network.toLowerCase().replace(" ", ""), DialogIcon.GLOBE);
      return new MLDonkeyPreferencePage(icon, getSectionTitle(network), store, false);
   }

   // The name that the core gives, if there is no translation.
   private static String getSectionTitle(String section) {
      String key = "p.node.section." + section.toLowerCase().replace(' ', '_');
      String translated = SResources.getString(key);
      return translated.equals(key) ? section : translated;
   }

   protected void createContents(Composite parent) {
      Collections.sort(this.options, Comparator.comparing(Option::getName, String.CASE_INSENSITIVE_ORDER));
      Composite top = new Composite(parent, SWT.NONE);
      top.setLayout(WidgetFactory.createGridLayout(3, 16, 12, 10, 8, false));
      top.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      if (this.canFilter) {
         new Label(top, SWT.NONE).setText(HeaderDialog.getLabelText("ti.refine"));
         this.filterText = new Text(top, SWT.BORDER | SWT.SEARCH | SWT.ICON_CANCEL);
         this.filterText.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
         Runnable filter = this::createFields;
         this.filterText.addModifyListener(event -> this.filterText.getDisplay().timerExec(FILTER_DELAY, filter));
         this.changedButton = new Button(top, SWT.CHECK);
         this.changedButton.setText(SResources.getString("l.changed"));
         this.changedButton.addListener(SWT.Selection, event -> this.createFields());
      }

      Label label = new Label(top, SWT.WRAP);
      label.setText(PreferenceTab.getInfo(this.options.isEmpty() ? "p.empty" : "p.mouseOverHelp"));
      label.setForeground(HeaderDialog.mix(top.getForeground(), top.getBackground(), 70));
      label.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 3, 1));
      this.area = new Composite(parent, SWT.NONE);
      this.area.setLayout(WidgetFactory.createGridLayout(1, 0, 0, 0, 0, false));
      this.area.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
      this.createFields();
   }

   private void createFields() {
      if (this.area.isDisposed()) {
         return;
      }

      Pattern pattern;
      try {
         pattern = Pattern.compile(this.canFilter ? this.filterText.getText() : "", Pattern.CASE_INSENSITIVE);
      } catch (PatternSyntaxException incompletePattern) {
         return;
      }

      this.area.setRedraw(false);
      this.keepChanges();
      this.getFields().clear();

      for (org.eclipse.swt.widgets.Control child : this.area.getChildren()) {
         child.dispose();
      }

      boolean onlyChanged = this.canFilter && this.changedButton.getSelection();
      PreferenceTab tab = new PreferenceTab(this, this.area);

      for (Option option : this.options) {
         if (pattern.matcher(option.getName()).find() && !(onlyChanged && option.getValue().equals(option.getDefaultValue()))) {
            this.createField(tab, option);
         }
      }

      tab.finish();
      this.area.layout();
      this.area.setRedraw(true);
   }

   private void createField(PreferenceTab tab, Option option) {
      String name = option.getName();
      String value = option.getValue();
      String toolTip = getToolTip(option);
      PreferenceField field;
      if (option.getType() == EnumTagType.BOOL || isBoolean(value)) {
         field = tab.addCheckText(name, name, toolTip);
      } else if (isInteger(value)) {
         field = tab.addNumberText(name, name, toolTip, Integer.MIN_VALUE, Integer.MAX_VALUE);
      } else {
         field = tab.addText(name, name, toolTip);
      }

      Object change = this.hiddenChanges.remove(name);
      if (change != null) {
         field.show(change);
      }
   }

   private static String getToolTip(Option option) {
      String description = option.getDescription();
      String text = description == null || description.isEmpty() ? option.getName() : description;
      String defaultValue = option.getDefaultValue();
      return defaultValue == null || defaultValue.isEmpty() ? text : text + "\n(" + SResources.getString("b.default") + ": " + defaultValue + ")";
   }

   private static boolean isBoolean(String value) {
      return value != null && (value.equalsIgnoreCase("true") || value.equalsIgnoreCase("false"));
   }

   private static boolean isInteger(String value) {
      try {
         Integer.parseInt(value);
         return true;
      } catch (NumberFormatException notANumber) {
         return false;
      }
   }

   private void keepChanges() {
      for (PreferenceField field : this.getFields()) {
         if (field.isChanged()) {
            this.hiddenChanges.put(field.getName(), field.getValue());
         }
      }
   }

   // An old core does not say the default values, and then only a text can be empty.
   protected void loadDefaults() {
      for (PreferenceField field : this.getFields()) {
         if (field instanceof PreferenceField.Line || !this.getStore().getDefaultString(field.getName()).isEmpty()) {
            field.loadDefault();
         }
      }
   }

   protected void save() {
      super.save();
      this.hiddenChanges.forEach((name, value) -> this.getStore().setValue(name, String.valueOf(value)));
      this.hiddenChanges.clear();
   }
}

package sancho.view.preferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;
import sancho.core.Sancho;
import sancho.model.mldonkey.NetworkCollection;
import sancho.model.mldonkey.Option;
import sancho.model.mldonkey.OptionCollection;
import sancho.model.mldonkey.enums.EnumNetwork;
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
   // The parts of Donkey with their own page. The core sends their options with the ones of Donkey.
   private static final Map<String, String> DONKEY_PARTS = Map.of("ED2K-Kademlia-", "Kademlia", "ED2K-Overnet-", "Overnet");
   // The ones that look like a network, but are a part of Donkey.
   private static final Map<String, String> DONKEY_NOTES = Map.of(
      "enable_kademlia", "p.partOfDonkey",
      "enable_overnet", "p.partOfDonkey",
      "enable_servers", "p.connectsToServers"
   );
   // Each start of the core gives them another default value by chance, so it means nothing.
   private static final Set<String> RANDOM_DEFAULTS = Set.of("BT-dht_port", "ED2K-Kademlia-port", "ED2K-Overnet-port", "ED2K-port");
   private final List<Option> options = new ArrayList<>();
   private final OptionCollection optionCollection;
   private final NetworkCollection networkCollection;
   private PreferenceTab tab;
   // The changes of the options that the filter hides.
   private final Map<String, Object> hiddenChanges = new HashMap<>();
   private final boolean canFilter;
   // It has the ones that turn on the networks.
   private boolean hasNetworks;
   // For a page of a network, the options that have to be on to use it.
   private List<String> enableOptions = List.of();
   private MLDonkeyPreferencePage corePage;
   private Composite area;
   private Text filterText;
   private Button changedButton;

   private MLDonkeyPreferencePage(DialogIcon icon, String title, MLDonkeyPreferenceStore store, boolean canFilter) {
      super(icon, title, SResources.getString("p.info.core"), store);
      this.optionCollection = store.getOptionCollection();
      this.networkCollection = Sancho.getCore().getNetworkCollection();
      this.canFilter = canFilter;
   }

   // The page of the core, with the others below it. The core gives each option a section, or the network it is for.
   static CPreferencePage createPages(MLDonkeyPreferenceStore store) {
      OptionCollection optionCollection = store.getOptionCollection();
      Map<String, MLDonkeyPreferencePage> sections = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
      Map<String, MLDonkeyPreferencePage> networks = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
      Map<String, MLDonkeyPreferencePage> donkeyParts = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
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
            String part = getDonkeyPart(option.getName());
            page = part != null
               ? donkeyParts.computeIfAbsent(part, key -> createNetwork(key, store, corePage))
               : networks.computeIfAbsent(plugin, key -> createNetwork(key, store, corePage));
         } else {
            page = advancedPage;
         }

         page.options.add(option);
         allPage.options.add(option);
      }

      if (!donkeyParts.isEmpty()) {
         MLDonkeyPreferencePage donkeyPage = networks.computeIfAbsent("Donkey", key -> createNetwork(key, store, corePage));
         donkeyParts.values().forEach(donkeyPage::addChild);
      }

      if (!networks.isEmpty()) {
         MLDonkeyPreferencePage networksPage = sections.computeIfAbsent(NETWORKS_SECTION, key -> createSection(key, store));
         networks.values().stream().sorted(Comparator.comparing(CPreferencePage::getTitle, String.CASE_INSENSITIVE_ORDER)).forEach(networksPage::addChild);
      }

      sections.values().forEach(corePage::addChild);
      if (!advancedPage.options.isEmpty()) {
         corePage.addChild(advancedPage);
      }

      corePage.addChild(allPage);
      return corePage;
   }

   // Null if the option is not of one of its parts.
   private static String getDonkeyPart(String name) {
      return DONKEY_PARTS.entrySet().stream().filter(entry -> name.startsWith(entry.getKey())).map(Map.Entry::getValue).findFirst().orElse(null);
   }

   private static MLDonkeyPreferencePage createSection(String section, MLDonkeyPreferenceStore store) {
      DialogIcon icon = SECTION_ICONS.getOrDefault(section.toLowerCase(), DialogIcon.GEAR);
      MLDonkeyPreferencePage page = new MLDonkeyPreferencePage(icon, getSectionTitle(section), store, false);
      page.hasNetworks = section.equalsIgnoreCase(NETWORKS_SECTION);
      return page;
   }

   private static MLDonkeyPreferencePage createNetwork(String network, MLDonkeyPreferenceStore store, MLDonkeyPreferencePage corePage) {
      NetworkOption networkOption = NetworkOption.findNetwork(network);
      EnumNetwork enumNetwork = EnumNetwork.stringToEnum(network);
      DialogIcon icon = enumNetwork != EnumNetwork.UNKNOWN ? enumNetwork.getIcon() : network.equalsIgnoreCase("Kademlia") ? DialogIcon.TRIANGLE_NODES : DialogIcon.GLOBE;
      String optionName = NetworkOption.getOptionName(networkOption == null ? network : networkOption.name());
      String title = networkOption == null ? getSectionTitle(network) : NetworkOption.getTitle(optionName);
      MLDonkeyPreferencePage page = new MLDonkeyPreferencePage(icon, title, store, false);
      page.corePage = corePage;
      page.enableOptions = networkOption != null && networkOption.isPartOfDonkey() ? List.of("enable_donkey", optionName) : List.of(optionName);
      return page;
   }

   // The pages of the networks that are off are not shown.
   boolean isVisible() {
      return this.enableOptions.stream().allMatch(optionName -> this.corePage.isOn(optionName));
   }

   // With the changes that are not saved yet. A core without the option always uses the network.
   private boolean isOn(String optionName) {
      for (Object name : new ArrayList<Object>(this.optionCollection.keySet())) {
         if (optionName.equalsIgnoreCase((String)name)) {
            Option option = (Option)this.optionCollection.get(name);
            Object change = this.findChange(option.getName());
            return change != null ? Boolean.TRUE.equals(change) : this.getUnavailableKey(option) == null && Boolean.parseBoolean(option.getValue());
         }
      }

      return true;
   }

   // The value that an option has in this page or in the ones below it, or null if it was not changed.
   private Object findChange(String name) {
      for (PreferenceField field : this.getFields()) {
         if (field.getName().equals(name) && field.isChanged()) {
            return field.getValue();
         }
      }

      Object change = this.hiddenChanges.get(name);
      for (CPreferencePage child : this.getChildren()) {
         if (change == null) {
            change = ((MLDonkeyPreferencePage)child).findChange(name);
         }
      }

      return change;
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
      label.setText(PreferenceTab.getInfo(this.options.isEmpty() ? "p.empty" : this.hasNetworks ? "p.network.help" : "p.mouseOverHelp"));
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
      this.tab = new PreferenceTab(this, this.area);
      this.tab.setRestartKey("p.restartCore");

      if (this.hasNetworks) {
         new NetworkList(this, this.tab).create(this.options.stream().filter(MLDonkeyPreferencePage::isInNetworkList).toList());
      }

      for (Option option : this.options) {
         if (this.hasNetworks && isInNetworkList(option)) {
            continue;
         }

         if (pattern.matcher(option.getName()).find() && !(onlyChanged && !this.isChanged(option))) {
            this.createField(option);
         }
      }

      this.tab.finish();
      this.area.layout();
      this.area.setRedraw(true);
   }

   private static boolean isInNetworkList(Option option) {
      return NetworkOption.isNetworkOption(option.getName()) && isBoolean(option.getValue());
   }

   private boolean isChanged(Option option) {
      String name = option.getName();
      return !RANDOM_DEFAULTS.contains(name) && this.getUnavailableKey(option) == null && !option.getValue().equals(option.getDefaultValue());
   }

   private void createField(Option option) {
      String name = option.getName();
      String value = option.getValue();
      String toolTip = getToolTip(option);
      String text = name;
      if (this.optionCollection.needsRestart(name)) {
         text += " " + PreferenceTab.RESTART_MARK;
         toolTip += "\n" + SResources.getString("p.restartCore");
      }

      if (this.optionCollection.isRestartPending(name)) {
         String usedValue = PreferenceTab.getValueText(this.optionCollection.getUsedValue(name));
         Color color = HeaderDialog.Tone.WARNING.getColor(this.area.getBackground());
         this.tab.withNote(SResources.getString("p.restartCore.pending"), HeaderDialog.format("p.restartCore.used", usedValue), color);
      }

      String unavailableKey = this.getUnavailableKey(option);
      if (unavailableKey != null) {
         this.tab.withNote(SResources.getString(unavailableKey), null, this.tab.getNoteColor());
      } else if (DONKEY_NOTES.containsKey(name)) {
         this.tab.withNote(SResources.getString(DONKEY_NOTES.get(name)), null, this.tab.getNoteColor());
      }

      PreferenceField field;
      if (option.getType() == EnumTagType.BOOL || isBoolean(value)) {
         field = this.tab.addCheckText(name, text, toolTip);
      } else if (isInteger(value)) {
         field = this.tab.addNumberText(name, text, toolTip, Integer.MIN_VALUE, Integer.MAX_VALUE);
      } else {
         field = this.tab.addText(name, text, toolTip);
      }

      this.prepareField(option, field);
   }

   // After its control was created.
   void prepareField(Option option, PreferenceField field) {
      if (this.getUnavailableKey(option) != null) {
         field.setUnavailable();
      }

      Object change = this.hiddenChanges.remove(option.getName());
      if (change != null && field.isAvailable()) {
         field.show(change);
      }
   }

   // The text that says why the option cannot be changed, or null if it can.
   String getUnavailableKey(Option option) {
      NetworkOption networkOption = NetworkOption.find(option.getName());
      if (networkOption != null && networkOption.isPartOfDonkey()) {
         Option donkeyOption = (Option)this.optionCollection.get("enable_donkey");
         String donkeyKey = donkeyOption == null ? null : this.getUnavailableKey(donkeyOption);
         if (donkeyKey != null) {
            return donkeyKey;
         }
      }

      return switch (option.getAvailability()) {
         case AVAILABLE -> null;
         case MISSING_NETWORK -> "p.missingNetwork";
         case UNAVAILABLE -> "p.unavailable";
         case UNKNOWN -> this.isMissingNetwork(option.getName()) ? "p.missingNetwork" : null;
      };
   }

   boolean isMissingNetwork(Option option) {
      return "p.missingNetwork".equals(this.getUnavailableKey(option));
   }

   // For the cores that do not say it: they have these options also for the networks that they were built without, and
   // then they do nothing.
   private boolean isMissingNetwork(String name) {
      // Sancho does not know this network, and no core has it: they only keep its option.
      if (name.equalsIgnoreCase("enable_openft")) {
         return this.networkCollection.size() > 0
            && Arrays.stream(this.networkCollection.getNetworks()).noneMatch(network -> network.getName().equalsIgnoreCase("OpenFT"));
      }

      NetworkOption networkOption = NetworkOption.find(name);
      EnumNetwork network = networkOption == null ? null : networkOption.getNetwork();
      return network != null && this.networkCollection.size() > 0 && this.networkCollection.getByEnum(network) == null;
   }

   // The list of networks does not have the names of the options.
   static String getNetworkToolTip(Option option) {
      String toolTip = getToolTip(option);
      return toolTip.startsWith(option.getName()) ? toolTip : option.getName() + "\n" + toolTip;
   }

   private static String getToolTip(Option option) {
      String description = option.getDescription();
      String text = description == null || description.isEmpty() ? option.getName() : description;
      String defaultValue = option.getDefaultValue();
      return defaultValue == null || defaultValue.isEmpty() || RANDOM_DEFAULTS.contains(option.getName()) ? text : text + "\n(" + SResources.getString("b.default") + ": " + defaultValue + ")";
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

   // Shows which options wait for a restart now.
   protected void refresh() {
      Point origin = this.tab.getControl().getOrigin();
      this.createFields();
      this.tab.getControl().setOrigin(origin);
   }

   boolean hasChanges() {
      return !this.hiddenChanges.isEmpty() || super.hasChanges();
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
         if (RANDOM_DEFAULTS.contains(field.getName())) {
            continue;
         }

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

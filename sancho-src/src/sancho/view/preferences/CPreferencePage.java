package sancho.view.preferences;

import java.util.ArrayList;
import java.util.List;
import org.eclipse.jface.preference.PreferenceStore;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.widgets.Composite;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.HeaderDialog;
import sancho.view.utility.dialogs.UnderlineTabRenderer;

/** A page of the preferences window. Its content is created the first time that it is shown. */
abstract class CPreferencePage {
   private final DialogIcon icon;
   private final String title;
   private final String info;
   private final PreferenceStore store;
   private final List<CPreferencePage> children = new ArrayList<>();
   private final List<PreferenceField> fields = new ArrayList<>();
   private Composite control;
   private Runnable changeListener = () -> {
   };

   protected CPreferencePage(DialogIcon icon, String title, String info, PreferenceStore store) {
      this.icon = icon;
      this.title = title;
      this.info = info;
      this.store = store;
   }

   // The parent has a grid of one column.
   protected abstract void createContents(Composite parent);

   Composite getControl(Composite parent) {
      if (this.control == null) {
         this.control = new Composite(parent, SWT.NONE);
         this.control.setLayout(WidgetFactory.createGridLayout(1, 0, 0, 0, 0, false));
         this.createContents(this.control);
      }

      return this.control;
   }

   boolean isCreated() {
      return this.control != null;
   }

   DialogIcon getIcon() {
      return this.icon;
   }

   String getTitle() {
      return this.title;
   }

   String getInfo() {
      return this.info;
   }

   PreferenceStore getStore() {
      return this.store;
   }

   void addChild(CPreferencePage page) {
      this.children.add(page);
   }

   List<CPreferencePage> getChildren() {
      return this.children;
   }

   // False for one of something that is off. It is not in the tree.
   boolean isVisible() {
      return true;
   }

   // Told when a value of this page may be another one.
   void setChangeListener(Runnable listener) {
      this.changeListener = listener;
   }

   protected void changed() {
      this.changeListener.run();
   }

   // Something that is not saved yet.
   boolean hasChanges() {
      return this.fields.stream().anyMatch(PreferenceField::isChanged);
   }

   // The saved value of one of its fields is now another one.
   boolean isOutdated() {
      return this.fields.stream().anyMatch(PreferenceField::isOutdated);
   }

   void addField(PreferenceField field) {
      this.fields.add(field);
      field.whenEdited(this::changed);
   }

   protected List<PreferenceField> getFields() {
      return this.fields;
   }

   protected static PreferenceTab createTab(CPreferencePage page, CTabFolder tabFolder, DialogIcon icon, String titleKey) {
      PreferenceTab tab = new PreferenceTab(page, tabFolder);
      createItem(tabFolder, icon, titleKey).setControl(tab.getControl());
      return tab;
   }

   // A tab with sections, each one with its own fields.
   protected static PreferenceSections createSections(CPreferencePage page, CTabFolder tabFolder, DialogIcon icon, String titleKey) {
      PreferenceSections sections = new PreferenceSections(page, tabFolder);
      createItem(tabFolder, icon, titleKey).setControl(sections.getControl());
      return sections;
   }

   private static CTabItem createItem(CTabFolder tabFolder, DialogIcon icon, String titleKey) {
      CTabItem item = new CTabItem(tabFolder, SWT.NONE);
      item.setText(HeaderDialog.escape(SResources.getString(titleKey)));
      UnderlineTabRenderer.setIcon(item, icon);
      return item;
   }

   // After the changes were applied with the window open.
   protected void refresh() {
   }

   protected void save() {
      this.fields.forEach(PreferenceField::save);
   }

   protected void loadDefaults() {
      this.fields.forEach(PreferenceField::loadDefault);
   }
}

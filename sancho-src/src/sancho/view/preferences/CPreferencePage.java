package sancho.view.preferences;

import java.util.ArrayList;
import java.util.List;
import org.eclipse.jface.preference.PreferenceStore;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.HeaderDialog;

/** A page of the preferences window. Its content is created the first time that it is shown. */
abstract class CPreferencePage {
   private final DialogIcon icon;
   private final String title;
   private final String info;
   private final PreferenceStore store;
   private final List<CPreferencePage> children = new ArrayList<>();
   private final List<PreferenceField> fields = new ArrayList<>();
   private Composite control;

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

   // A picture for the list of pages, in place of the icon, or null.
   Image getPicture() {
      return null;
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

   void addField(PreferenceField field) {
      this.fields.add(field);
   }

   protected List<PreferenceField> getFields() {
      return this.fields;
   }

   protected static PreferenceTab createTab(CPreferencePage page, CTabFolder tabFolder, String titleKey) {
      CTabItem item = new CTabItem(tabFolder, SWT.NONE);
      item.setText(HeaderDialog.escape(SResources.getString(titleKey)));
      PreferenceTab tab = new PreferenceTab(page, tabFolder);
      item.setControl(tab.getControl());
      return tab;
   }

   protected void save() {
      this.fields.forEach(PreferenceField::save);
   }

   protected void loadDefaults() {
      this.fields.forEach(PreferenceField::loadDefault);
   }
}

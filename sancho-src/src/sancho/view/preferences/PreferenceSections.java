package sancho.view.preferences;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.StackLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.SectionBar;

/** A tab with many options, divided in sections. Each one has its button in the row below the tabs. */
class PreferenceSections {
   private static final int MARGIN = 16;
   private final CPreferencePage page;
   private final Composite control;
   private final SectionBar sectionBar;
   private final Composite sectionArea;
   private final StackLayout stackLayout = new StackLayout();

   PreferenceSections(CPreferencePage page, Composite parent) {
      this.page = page;
      this.control = new Composite(parent, SWT.NONE);
      this.control.setLayout(WidgetFactory.createGridLayout(1, 0, 0, 0, 0, false));
      this.sectionBar = new SectionBar(this.control, this::show);
      GridData gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
      gridData.horizontalIndent = MARGIN;
      gridData.verticalIndent = 12;
      this.sectionBar.setLayoutData(gridData);
      this.sectionArea = new Composite(this.control, SWT.NONE);
      this.sectionArea.setLayout(this.stackLayout);
      this.sectionArea.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
   }

   Composite getControl() {
      return this.control;
   }

   PreferenceTab addSection(String titleKey) {
      this.sectionBar.addSection(SResources.getString(titleKey));
      PreferenceTab tab = new PreferenceTab(this.page, this.sectionArea);
      if (this.stackLayout.topControl == null) {
         this.stackLayout.topControl = tab.getControl();
      }

      return tab;
   }

   private void show(int index) {
      this.stackLayout.topControl = this.sectionArea.getChildren()[index];
      this.sectionArea.layout();
   }
}

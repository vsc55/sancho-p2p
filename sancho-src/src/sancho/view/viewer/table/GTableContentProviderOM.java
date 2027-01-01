package sancho.view.viewer.table;

import sancho.utility.MyObservable;
import sancho.utility.ObjectMap;
import sancho.view.utility.SResources;
import sancho.view.viewer.GView;

public abstract class GTableContentProviderOM extends GTableContentProvider {
   protected boolean updateOnUpdate;

   public GTableContentProviderOM(GView gView) {
      super(gView);
   }

   public Object[] getElements(Object input) {
      if (input instanceof ObjectMap) {
         synchronized (input) {
            ObjectMap objectMap = (ObjectMap)input;
            objectMap.clearAllLists();
            return objectMap.getKeyArray();
         }
      } else {
         return GTableContentProvider.EMPTY_ARRAY;
      }
   }

   public void setActive(boolean active) {
      if (active && this.needsRefresh) {
         this.refreshHeaderLabel();
      }

      super.setActive(active);
   }

   public void setVisible(boolean visible) {
      if (visible && this.needsRefresh) {
         this.refreshHeaderLabel();
      }

      super.setVisible(visible);
   }

   private void refreshHeaderLabel() {
      ObjectMap objectMap = this.getObjectMap(this.gView.getViewer().getInput());
      if (objectMap != null) {
         this.updateHeaderLabel(objectMap.size());
      }
   }

   // The objects that the table shows for that input, or null.
   protected ObjectMap getObjectMap(Object input) {
      return input instanceof ObjectMap ? (ObjectMap)input : null;
   }

   public void update(MyObservable observable, Object arg, int type) {
      this.onUpdate((ObjectMap)observable, arg, type);
   }

   public void onUpdate(ObjectMap objectMap, Object arg, int type) {
      if (this.gView != null && !this.gView.isDisposed()) {
         if (this.gView.isActive() && this.gView.isVisible()) {
            this.gView.getComposite().getDisplay().asyncExec(new Runnable() {
               public void run() {
                  if (GTableContentProviderOM.this.gView != null && !GTableContentProviderOM.this.gView.isDisposed()) {
                     switch (type) {
                        case 0:
                           if (objectMap.added()) {
                              GTableContentProviderOM.this.tableViewer.add(objectMap.getAndClearAdded());
                           }

                           GTableContentProviderOM.this.showCount(objectMap);
                           break;
                        case 1:
                           if (objectMap.updated()) {
                              GTableContentProviderOM.this.tableViewer.update(objectMap.getAndClearUpdated(), SResources.SA_Z);
                              if (GTableContentProviderOM.this.updateOnUpdate) {
                                 GTableContentProviderOM.this.updateHeaderLabel(objectMap.size());
                              }
                           }
                           break;
                        case 2:
                           if (objectMap.removed()) {
                              GTableContentProviderOM.this.tableViewer.remove(objectMap.getAndClearRemoved());
                           }

                           GTableContentProviderOM.this.showCount(objectMap);
                     }
                  }
               }
            });
         } else {
            this.needsRefresh = true;
         }
      }
   }

   // Also when there is nothing to add or remove: a refresh of the whole table can have done it before, without the number.
   private void showCount(ObjectMap objectMap) {
      if (this.tableViewer.getInput() != null) {
         this.updateHeaderLabel(objectMap.size());
      }
   }

   protected abstract void updateHeaderLabel(int count);
}

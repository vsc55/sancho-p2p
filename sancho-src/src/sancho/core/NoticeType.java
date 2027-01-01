package sancho.core;

/** How important a notice is, from less to more. */
public enum NoticeType {
   INFO("info", "status.type.info"),
   WARNING("warning", "status.type.warning"),
   // What was asked has not been done.
   ERROR("error", "status.type.error");

   private final String imageName;
   private final String textKey;

   NoticeType(String imageName, String textKey) {
      this.imageName = imageName;
      this.textKey = textKey;
   }

   public String getImageName() {
      return this.imageName;
   }

   public String getTextKey() {
      return this.textKey;
   }
}

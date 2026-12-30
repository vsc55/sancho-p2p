package sancho.model.mldonkey;

import sancho.model.mldonkey.utility.MessageBuffer;
import sancho.view.utility.SResources;

/** The answer of the core to one request of {@link AccountCollection} (opcode 62). */
public class AccountResult {
   public static final int USER_EXISTS = 3;
   public static final int GROUP_EXISTS = 11;
   private static final int DONE = 0;
   private static final int VALUE_NOT_VALID = 16;
   private static final int DONE_NOT_SAVED = 18;
   private final int request;
   private final int opcode;
   private final int code;
   private final String name;
   private final String coreText;

   AccountResult(MessageBuffer buffer) {
      this.request = buffer.getInt32();
      this.opcode = buffer.getUInt16();
      this.code = buffer.getUInt16();
      this.name = buffer.getString();
      this.coreText = buffer.getString();
   }

   public int getRequest() {
      return this.request;
   }

   public int getCode() {
      return this.code;
   }

   public boolean isDone() {
      return this.code == DONE || this.code == DONE_NOT_SAVED;
   }

   // The change is made, but a restart of the core can lose it.
   public boolean isNotSaved() {
      return this.code == DONE_NOT_SAVED;
   }

   // Codes and requests that are not known here show the text of the core (always in English),
   // so the core can add new ones without a new protocol version.
   public String getMessage() {
      if (this.isDone()) {
         String message = this.format("ac.done." + this.opcode);
         return this.isNotSaved() ? message + " " + SResources.getString("ac.notSaved") : message;
      }

      String message = this.format("ac.error." + this.code);
      return this.code == VALUE_NOT_VALID ? message + " " + this.coreText : message;
   }

   private String format(String key) {
      String text = SResources.getString(key);
      return text.equals(key) ? this.coreText : text.replace("{0}", this.name);
   }
}

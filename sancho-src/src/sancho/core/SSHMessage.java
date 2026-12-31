package sancho.core;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.HeaderDialog;

/** A text of JSch, which only writes in English, translated. One that is not known here stays as it is. */
final class SSHMessage {
   private enum Kind {
      UNKNOWN_HOST("The authenticity of host '(.*)' can't be established\\.\\s*(.*) key fingerprint is (.*)\\.\\s*Are you sure .*", "dlg.ssh.question", "dlg.ssh.unknown"),
      CHANGED_KEY(
         "WARNING: REMOTE HOST IDENTIFICATION HAS CHANGED!.*The fingerprint for the (.*) key sent by the remote host (.*) is\\s*(\\S*)\\.\\s*Please contact .*",
         "dlg.ssh.question",
         "dlg.ssh.changed"
      ),
      REVOKED_KEY("The (\\S*) host key for (.*) is marked as revoked\\..*", "dlg.ssh.message", "dlg.ssh.revoked"),
      MISSING_FILE("(?:The parent directory )?(.*) does not exist\\.\\s*Are you sure you want to create it\\?", "dlg.ssh.save", "dlg.ssh.create"),
      FILE_NOT_CREATED("(.*) has not been created\\.", "dlg.ssh.notSaved", "dlg.ssh.notCreated"),
      FILE_CREATED("(.*) has been succes+fully created\\..*", "dlg.ssh.saved", "dlg.ssh.created"),
      PASSWORD("Password for (.*)", "dlg.password.ssh", "dlg.ssh.password"),
      PASSPHRASE("Passphrase for (.*)", "dlg.password.ssh", "dlg.ssh.passphrase"),
      // Why the tunnel could not be opened.
      REJECTED_KEY("(?:reject HostKey|HostKey has been changed|UnknownHostKey): .*", "dlg.noTunnel.heading", "dlg.ssh.rejected"),
      BAD_LOGIN("Auth fail.*", "dlg.noTunnel.heading", "dlg.ssh.badLogin"),
      CANCELLED_LOGIN("Auth cancel.*", "dlg.noTunnel.heading", "dlg.ssh.cancelled"),
      INVALID_KEY("invalid privatekey.*", "dlg.noTunnel.heading", "dlg.ssh.invalidKey"),
      NO_ANSWER("timeout: socket is not established", "dlg.noTunnel.heading", "hm.test.noAnswer");

      private final Pattern pattern;
      private final String headingKey;
      private final String textKey;

      Kind(String regex, String headingKey, String textKey) {
         this.pattern = Pattern.compile(regex, Pattern.DOTALL);
         this.headingKey = headingKey;
         this.textKey = textKey;
      }
   }

   private final String heading;
   private final String text;
   private final boolean dangerous;

   private SSHMessage(String heading, String text, boolean dangerous) {
      this.heading = heading;
      this.text = text;
      this.dangerous = dangerous;
   }

   // Why the tunnel was not opened. JSch puts the name of the Java class before the message of the cause.
   static String getReason(Exception exception, String address) {
      Throwable cause = exception.getCause();
      if (cause instanceof UnknownHostException) {
         return SResources.getString("dlg.noHost.heading");
      } else if (cause instanceof ConnectException) {
         return HeaderDialog.format("dlg.noCore.info", address);
      } else if (cause instanceof SocketTimeoutException) {
         return SResources.getString("hm.test.noAnswer");
      } else {
         String reason = cause != null && cause.getMessage() != null ? cause.getMessage() : exception.getMessage();
         return reason == null ? "" : translate(reason, "dlg.noTunnel.heading").getText();
      }
   }

   static SSHMessage translate(String message, String otherHeadingKey) {
      return Arrays.stream(Kind.values())
         .map(kind -> translate(message.trim(), kind))
         .filter(translated -> translated != null)
         .findFirst()
         .orElseGet(() -> new SSHMessage(SResources.getString(otherHeadingKey), message, message.contains("HAS CHANGED")));
   }

   private static SSHMessage translate(String message, Kind kind) {
      Matcher matcher = kind.pattern.matcher(message);
      if (!matcher.matches()) {
         return null;
      }

      String[] values = new String[matcher.groupCount()];

      for (int i = 0; i < values.length; i++) {
         values[i] = matcher.group(i + 1).trim();
      }

      // A key that is not the one of the last time can be another computer in the middle.
      return new SSHMessage(
         SResources.getString(kind.headingKey), HeaderDialog.format(kind.textKey, values), kind == Kind.CHANGED_KEY || kind == Kind.REVOKED_KEY
      );
   }

   String getHeading() {
      return this.heading;
   }

   String getText() {
      return this.text;
   }

   boolean isDangerous() {
      return this.dangerous;
   }
}

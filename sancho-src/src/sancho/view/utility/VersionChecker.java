package sancho.view.utility;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.eclipse.swt.widgets.Shell;
import sancho.core.Sancho;
import sancho.utility.VersionInfo;
import sancho.view.StatusLine;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.NoticeDialog;
import sancho.view.utility.dialogs.VersionDialog;

public class VersionChecker implements Runnable {
   URL url;
   Shell shell;
   String newVersion;
   StatusLine statusLine;
   // Interactive = triggered by the Help menu: show an explicit message box for every outcome
   // (up to date / new version / error). The automatic startup check is non-interactive: it
   // only updates the status line, and pops up only when a newer version exists.
   boolean interactive;

   public VersionChecker(Shell shell, StatusLine statusLine, int delay, boolean interactive) {
      this.shell = shell;
      this.statusLine = statusLine;
      this.interactive = interactive;
      shell.getDisplay().timerExec(delay, this);
   }

   public void run() {
      // Background worker: fetch the latest published version off the UI thread.
      Thread thread = new Thread(new Runnable() {
         public void run() {
            try {
               VersionChecker.this.url = new URL(VersionInfo.getReleasesApiURL());
            } catch (MalformedURLException malformedURLException) {
               Sancho.pDebug("VersionChecker: " + malformedURLException);
               return;
            }

            try {
               URLConnection connection = VersionChecker.this.url.openConnection();
               connection.setConnectTimeout(10000);
               connection.setReadTimeout(10000);
               StringBuffer buffer = new StringBuffer(64);
               buffer.append(VersionInfo.getName());
               buffer.append("/");
               buffer.append(VersionInfo.getVersion());
               buffer.append(" ");
               buffer.append("(");
               buffer.append(System.getProperty("os.name"));
               buffer.append(" ");
               buffer.append(System.getProperty("os.version"));
               buffer.append("/");
               buffer.append(VersionInfo.getSWTPlatform());
               buffer.append(")");
               buffer.append(" ");
               buffer.append("(");
               buffer.append(System.getProperty("java.vm.name"));
               buffer.append(" ");
               buffer.append(System.getProperty("java.vm.version"));
               buffer.append(")");
               connection.setRequestProperty("User-Agent", buffer.toString());
               // GitHub's REST API requires a User-Agent (set above) and recommends this Accept.
               connection.setRequestProperty("Accept", "application/vnd.github+json");
               BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
               StringBuffer body = new StringBuffer(256);
               String line;
               while ((line = reader.readLine()) != null) {
                  body.append(line);
               }

               reader.close();
               VersionChecker.this.newVersion = parseTagName(body.toString());
               if (!VersionChecker.this.shell.isDisposed() && !VersionChecker.this.shell.getDisplay().isDisposed()) {
                  // Success: report the fetched version back on the UI thread.
                  VersionChecker.this.shell.getDisplay().asyncExec(new Runnable() {
                     public void run() {
                        VersionChecker checker = VersionChecker.this;
                        String version = checker.newVersion;
                        // A dead/parked update host can answer with HTML (or an empty body -> null)
                        // instead of a version string. Only act when it actually looks like a version,
                        // so we don't show a bogus "latest version" text or a false new-version popup
                        // (and don't NPE on a null line).
                        boolean isVersion = version != null && version.matches("\\d+(\\.\\d+)*(-\\d+)?");
                        if (checker.shell != null && !checker.shell.isDisposed()) {
                           if (checker.statusLine != null && isVersion) {
                              checker.statusLine
                                 .setText(
                                    "["
                                       + VersionInfo.getName()
                                       + "] "
                                       + SResources.getString("l.current")
                                       + VersionInfo.getVersion()
                                       + " / "
                                       + SResources.getString("l.latest")
                                       + version
                                 );
                           }

                           if (isVersion) {
                              if (isNewer(version, VersionInfo.getVersion())) {
                                 // A newer release exists: show it — always for a manual check,
                                 // for the automatic one only if the pop-up preference is on.
                                 if (checker.interactive || PreferenceLoader.loadBoolean("versionCheckPopup")) {
                                    new VersionDialog(checker.shell, version).open();
                                 }
                              } else if (checker.interactive) {
                                 // Manual check, already up to date: say so explicitly.
                                 NoticeDialog.open(checker.shell, DialogIcon.CHECK, SResources.getString("dlg.version.current"), "Sancho " + VersionInfo.getVersion(), "");
                              }
                           } else if (checker.interactive) {
                              // Manual check but the server returned no usable version string.
                              NoticeDialog.openProblem(checker.shell, SResources.getString("dlg.version.unknown"), SResources.getString("dlg.version.later"), "");
                           }
                        }
                     }
                  });
               }
            } catch (IOException ioException) {
               Sancho.pDebug("VersionChecker: " + ioException);
               // Failure: note that the version check could not reach the server.
               VersionChecker.this.shell.getDisplay().asyncExec(new Runnable() {
                  public void run() {
                     VersionChecker checker = VersionChecker.this;
                     if (checker.shell == null || checker.shell.isDisposed()) {
                        return;
                     }

                     if (checker.statusLine != null) {
                        checker.statusLine.setText(SResources.getString("l.versionCheckUnavailable"));
                     }

                     if (checker.interactive) {
                        // Manual check: surface the failure explicitly instead of only the status line.
                        NoticeDialog.openProblem(checker.shell, SResources.getString("dlg.version.unknown"), SResources.getString("dlg.version.later"), "");
                     }
                  }
               });
            }
         }
      });
      thread.setDaemon(true);
      thread.start();
   }

   // Extract the release tag (e.g. "tag_name":"0.9.4-76") from the GitHub API JSON, stripping
   // a leading "v" if present. Returns null when no tag is found (e.g. a rate-limit/error body),
   // which the caller treats the same as "no update info".
   private static String parseTagName(String json) {
      Matcher matcher = Pattern.compile("\"tag_name\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
      if (matcher.find()) {
         String tag = matcher.group(1);
         if (tag.startsWith("v") || tag.startsWith("V")) {
            tag = tag.substring(1);
         }

         return tag;
      }

      return null;
   }

   // Both are numbers separated by dots, and the last one can go after a hyphen.
   private static boolean isNewer(String version, String current) {
      String[] parts = version.split("[.-]");
      String[] currentParts = current.split("[.-]");
      for (int i = 0; i < Math.max(parts.length, currentParts.length); i++) {
         int difference = getNumber(parts, i) - getNumber(currentParts, i);
         if (difference != 0) {
            return difference > 0;
         }
      }

      return false;
   }

   private static int getNumber(String[] parts, int index) {
      try {
         return index < parts.length ? Integer.parseInt(parts[index]) : 0;
      } catch (NumberFormatException notNumber) {
         return 0;
      }
   }
}

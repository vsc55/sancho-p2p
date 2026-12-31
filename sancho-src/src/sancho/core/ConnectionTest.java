package sancho.core;

import com.jcraft.jsch.ChannelDirectTCPIP;
import com.jcraft.jsch.JSchException;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Timer;
import java.util.TimerTask;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import sancho.model.mldonkey.utility.MessageEncoder;
import sancho.utility.SwissArmy;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.HeaderDialog;
import sancho.view.utility.setupWizard.HostObject;

/** Tries the data of a host, with a connection of its own that does not change the one of Sancho. */
public final class ConnectionTest {
   private static final int MAX_HELLO_LENGTH = 1024;
   private static final int MAX_TEXT_LENGTH = 65536;
   private final HostObject host;
   private final boolean onlyTunnel;
   private final int timeoutSeconds = PreferenceLoader.loadInt("connectionTimeout");
   private volatile boolean cancelled;
   private volatile boolean expired;
   private SSHTunnel tunnel;
   private Socket socket;

   /** Gets the result in the thread of the interface, unless the test is cancelled. */
   public interface Listener {
      void testEnded(boolean successful, String text);
   }

   private static final class Problem extends Exception {
      Problem(String text) {
         super(text);
      }
   }

   // The host must not change during the test.
   public ConnectionTest(HostObject host, boolean onlyTunnel) {
      this.host = host;
      this.onlyTunnel = onlyTunnel;
   }

   public void start(Shell shell, Listener listener) {
      Display display = shell.getDisplay();
      SSHQuestions questions = new SSHQuestions(display, shell, () -> !this.cancelled && !shell.isDisposed(), this.host);
      Thread thread = new Thread(() -> this.run(display, questions, listener), "Connection test");
      thread.setDaemon(true);
      thread.start();
   }

   public void cancel() {
      this.cancelled = true;
      this.close();
   }

   private void run(Display display, SSHQuestions questions, Listener listener) {
      boolean successful = false;
      String text;

      try {
         text = this.test(questions);
         successful = true;
      } catch (Problem problem) {
         text = problem.getMessage();
      } catch (RuntimeException exception) {
         exception.printStackTrace();
         text = exception.toString();
      } finally {
         this.close();
      }

      boolean isSuccessful = successful;
      String result = text;
      if (!display.isDisposed()) {
         display.asyncExec(() -> {
            if (!this.cancelled) {
               listener.testEnded(isSuccessful, result);
            }
         });
      }
   }

   private synchronized void close() {
      if (this.socket != null) {
         try {
            this.socket.close();
         } catch (IOException exception) {
            System.err.println("ConnectionTest: " + exception);
         }
      }

      if (this.tunnel != null) {
         this.tunnel.close();
      }
   }

   private String test(SSHQuestions questions) throws Problem {
      String result = "";
      if (this.host.use_ssh) {
         this.openTunnel(questions);
         result = HeaderDialog.format("hm.test.tunnel", this.tunnel.getServerVersion().replaceFirst("^SSH-[\\d.]+-", ""), this.host.getRemoteAddress());
      }

      Timer timer = new Timer(true);
      timer.schedule(new TimerTask() {
         public void run() {
            ConnectionTest.this.expired = true;
            ConnectionTest.this.close();
         }
      }, this.timeoutSeconds * 1000L);

      try {
         if (this.onlyTunnel) {
            this.connectThroughTunnel(null);
         } else if (this.host.entersTunnel()) {
            result = HeaderDialog.format("hm.test.throughTunnel", this.connectThroughTunnel(this::logIn));
         } else {
            result = this.connectDirectly();
         }
      } finally {
         timer.cancel();
      }

      this.checkLocalPort();
      return result;
   }

   private void openTunnel(SSHQuestions questions) throws Problem {
      SSHTunnel newTunnel = new SSHTunnel(this.host, questions);
      synchronized (this) {
         this.tunnel = newTunnel;
      }

      try {
         newTunnel.open(this.timeoutSeconds);
      } catch (JSchException exception) {
         String reason = SSHMessage.getReason(exception, this.host.ssh_host + ":" + this.host.ssh_port);
         throw new Problem(SResources.getString("dlg.noTunnel.heading") + ". " + reason);
      }
   }

   private interface Login {
      String logIn(InputStream input, OutputStream output) throws IOException, Problem;
   }

   // Without a login, it only checks that something answers at the other end.
   private String connectThroughTunnel(Login login) throws Problem {
      try {
         ChannelDirectTCPIP channel = this.tunnel.createCoreChannel();
         InputStream input = channel.getInputStream();
         OutputStream output = channel.getOutputStream();
         channel.connect(this.timeoutSeconds * 1000);
         return login == null ? "" : login.logIn(input, output);
      } catch (JSchException | IOException exception) {
         throw new Problem(HeaderDialog.format("hm.test.notForwarded", this.host.getRemoteAddress()));
      }
   }

   private String connectDirectly() throws Problem {
      Socket newSocket = new Socket();
      synchronized (this) {
         this.socket = newSocket;
      }

      try {
         newSocket.connect(new InetSocketAddress(this.host.hostname, this.host.port), this.timeoutSeconds * 1000);
         return this.logIn(newSocket.getInputStream(), newSocket.getOutputStream());
      } catch (UnknownHostException exception) {
         throw new Problem(SResources.getString("dlg.noHost.heading") + ": " + this.host.hostname);
      } catch (IOException exception) {
         throw new Problem(HeaderDialog.format("dlg.noCore.info", this.host.getAddress()) + ". " + SResources.getString("dlg.noCore.text"));
      }
   }

   // The same messages as MLDonkeyCore, but only until the core says whether the user can enter.
   private String logIn(InputStream input, OutputStream output) throws Problem {
      boolean answered = false;
      boolean loggedIn = false;

      try {
         MessageEncoder encoder = new MessageEncoder(output);
         DataInputStream data = new DataInputStream(input);
         encoder.send((short)0, new Object[]{Integer.valueOf(MLDonkeyCore.MAX_PROTOCOL)});
         int length = readLength(data);
         answered = true;
         if (length < 6 || length > MAX_HELLO_LENGTH) {
            throw new Problem(SResources.getString("hm.test.notCore"));
         }

         ByteBuffer hello = readContent(data, length);
         if (hello.getShort() != 0) {
            throw new Problem(SResources.getString("hm.test.notCore"));
         }

         int protocol = Math.min(hello.getInt(), MLDonkeyCore.MAX_PROTOCOL);
         encoder.send((short)52, new Object[]{this.host.password, this.host.username});
         if (protocol > 29) {
            encoder.send((short)65, null);
         }

         while (true) {
            length = readLength(data);
            int opcode = Short.reverseBytes(data.readShort());
            if (opcode == 47) {
               throw new Problem(this.getRejection(readContent(data, length - 2), protocol));
            } else if (opcode == 58 && length < MAX_TEXT_LENGTH) {
               return HeaderDialog.format("hm.test.version", this.host.username, readString(readContent(data, length - 2)), String.valueOf(protocol));
            }

            data.skipNBytes(length - 2);
            loggedIn = loggedIn || opcode == 1 || opcode == 49;
            if (loggedIn && protocol <= 29) {
               return this.getLoginText();
            }
         }
      } catch (IOException exception) {
         // A core that sends a lot can take longer to say its version.
         if (loggedIn) {
            return this.getLoginText();
         }

         boolean refused = !answered && !this.expired && (exception instanceof EOFException || exception instanceof SocketException);
         throw new Problem(
            refused
               ? SResources.getString("dlg.denied.heading") + ". " + SResources.getString("dlg.denied.text")
               : SResources.getString("hm.test.noAnswer")
         );
      }
   }

   private String getLoginText() {
      return HeaderDialog.format("hm.test.login", this.host.username);
   }

   private String getRejection(ByteBuffer content, int protocol) {
      int lockSeconds = protocol >= 42 && content.remaining() >= 4 ? content.getInt() : 0;
      return lockSeconds > 0
         ? HeaderDialog.format("l.loginLocked", SwissArmy.calcTimeOfSeconds(lockSeconds))
         : SResources.getString("dlg.badLogin.heading") + ": " + HeaderDialog.format("dlg.badLogin.info", this.host.username, this.host.hostname);
   }

   private static int readLength(DataInputStream data) throws IOException {
      return Integer.reverseBytes(data.readInt());
   }

   private static ByteBuffer readContent(DataInputStream data, int length) throws IOException {
      byte[] bytes = new byte[length];
      data.readFully(bytes);
      return ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
   }

   private static String readString(ByteBuffer content) {
      byte[] bytes = new byte[Math.min(content.getShort() & 0xFFFF, content.remaining())];
      content.get(bytes);
      return new String(bytes, StandardCharsets.UTF_8);
   }

   // With its local port in use there is no tunnel: Sancho would connect to the program that has the port.
   private void checkLocalPort() throws Problem {
      if (this.host.use_ssh && SwissArmy.portInUse(this.host.ssh_lport)) {
         CoreFactory factory = Sancho.getCoreFactory();
         if (!(factory instanceof SSHCoreFactory) || !((SSHCoreFactory)factory).isLocalPort(this.host.ssh_lport)) {
            throw new Problem(HeaderDialog.format("hm.test.portInUse", String.valueOf(this.host.ssh_lport)));
         }
      }
   }
}

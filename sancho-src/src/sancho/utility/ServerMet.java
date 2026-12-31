package sancho.utility;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.UnknownHostException;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;

/** Reads a server.met file, the list of eDonkey servers that eMule and others use. */
final class ServerMet {
   private static final int COMPACT_NAME = 0x80;
   // A server with the port of the clients is a false one.
   private static final int CLIENT_PORT = 4662;

   private ServerMet() {
   }

   static boolean isServerMet(byte start) {
      return start == (byte)0xE0 || start == 0x0E || start == 0x0F;
   }

   private static boolean isPublic(InetAddress host) {
      return host.getAddress()[0] != 0
         && !host.isLoopbackAddress()
         && !host.isSiteLocalAddress()
         && !host.isLinkLocalAddress()
         && !host.isMulticastAddress();
   }

   // Null if it is not a right file. It leaves out the servers that the core would leave out too.
   static List<InetSocketAddress> read(byte[] file) {
      ByteBuffer buffer = ByteBuffer.wrap(file).order(ByteOrder.LITTLE_ENDIAN);

      try {
         if (!isServerMet(buffer.get())) {
            return null;
         }

         int count = buffer.getInt();
         List<InetSocketAddress> servers = new ArrayList<>();

         for (int i = 0; i < count; i++) {
            byte[] address = new byte[4];
            buffer.get(address);
            int port = Short.toUnsignedInt(buffer.getShort());
            int tags = buffer.getInt();

            for (int tag = 0; tag < tags; tag++) {
               skipTag(buffer);
            }

            InetAddress host = InetAddress.getByAddress(address);
            if (isPublic(host) && port != 0 && port != CLIENT_PORT) {
               servers.add(new InetSocketAddress(host, port));
            }
         }

         return servers;
      } catch (BufferUnderflowException | IllegalArgumentException | UnknownHostException notRight) {
         return null;
      }
   }

   // The name, the players and so on: the core asks each server for them.
   private static void skipTag(ByteBuffer buffer) {
      int type = Byte.toUnsignedInt(buffer.get());
      if ((type & COMPACT_NAME) != 0) {
         type &= ~COMPACT_NAME;
         buffer.get();
      } else {
         skip(buffer, Short.toUnsignedInt(buffer.getShort()));
      }

      switch (type) {
         case 0x01:
            skip(buffer, 16);
            break;
         case 0x02:
            skip(buffer, Short.toUnsignedInt(buffer.getShort()));
            break;
         case 0x03:
         case 0x04:
            skip(buffer, 4);
            break;
         case 0x08:
            skip(buffer, 2);
            break;
         case 0x09:
            skip(buffer, 1);
            break;
         case 0x0B:
            skip(buffer, 8);
            break;
         default:
            // From 0x11 to 0x20, a text of 1 to 16 bytes.
            if (type < 0x11 || type > 0x20) {
               throw new IllegalArgumentException("Tag " + type);
            }

            skip(buffer, type - 0x10);
      }
   }

   private static void skip(ByteBuffer buffer, int length) {
      if (length > buffer.remaining()) {
         throw new BufferUnderflowException();
      }

      buffer.position(buffer.position() + length);
   }
}

package network;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Listens for discovery announcements. When a message arrives, it parses the name and port.
 */
public class DiscoveryListener implements Runnable {
    private final int udpPort;
    private volatile boolean running = true;
    // Simple in-memory map of discovered peers: ip -> info
    private final Map<String, PeerInfo> peers = new HashMap<>();

    public DiscoveryListener(int udpPort) { this.udpPort = udpPort; }

    public void stop() { running = false; }

    public Map<String, PeerInfo> getPeersSnapshot() {
        synchronized (peers) {
            return new HashMap<>(peers);
        }
    }

    @Override
    public void run() {
        byte[] buf = new byte[1024];
        try (DatagramSocket socket = new DatagramSocket(udpPort)) {
            while (running) {
                DatagramPacket packet = new DatagramPacket(buf, buf.length);
                socket.receive(packet);
                String msg = new String(packet.getData(), packet.getOffset(), packet.getLength(), StandardCharsets.UTF_8);
                if (!msg.startsWith("P2P_XENDER;")) continue;
                // parse simple format: P2P_XENDER;name=Foo;port=9000
                String[] parts = msg.split(";");
                String name = "unknown";
                int port = -1;
                for (String p : parts) {
                    if (p.startsWith("name=")) name = p.substring(5);
                    if (p.startsWith("port=")) {
                        try { port = Integer.parseInt(p.substring(5)); } catch (NumberFormatException ignored) {}
                    }
                }
                String ip = packet.getAddress().getHostAddress();
                PeerInfo pi = new PeerInfo(name, ip, port, System.currentTimeMillis());
                synchronized (peers) { peers.put(ip + ":" + port, pi); }
                // For demo print
               // System.out.println("Discovered peer: " + pi);
            }
        } catch (Exception e) {
            System.err.println("DiscoveryListener error: " + e.getMessage());
        }
    }

    public static class PeerInfo {
        public final String name;
        public final String ip;
        public final int port;
        public final long lastSeen;

        public PeerInfo(String name, String ip, int port, long lastSeen) {
            this.name = name; this.ip = ip; this.port = port; this.lastSeen = lastSeen;
        }

        @Override
        public String toString() {
            return String.format("%s@%s:%d (seen %d)", name, ip, port, lastSeen);
        }
    }
}
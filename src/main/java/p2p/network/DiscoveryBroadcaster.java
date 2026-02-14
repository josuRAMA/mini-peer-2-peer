package network;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

/**
 * Periodically broadcasts a discovery announcement to the local network.
 * Message format: "P2P_XENDER;name=DeviceName;port=9000"
 */
public class DiscoveryBroadcaster implements Runnable {
    private final String deviceName;
    private final int tcpPort;
    private final int udpPort;
    private volatile boolean running = true;
    private final int intervalMs;

    public DiscoveryBroadcaster(String deviceName, int tcpPort, int udpPort, int intervalMs) {
        this.deviceName = deviceName;
        this.tcpPort = tcpPort;
        this.udpPort = udpPort;
        this.intervalMs = intervalMs;
    }

    public void stop() { running = false; }

    @Override
    public void run() {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setBroadcast(true);
            String message = String.format("P2P_XENDER;name=%s;port=%d", deviceName, tcpPort);
            byte[] data = message.getBytes(StandardCharsets.UTF_8);

            InetAddress broadcast = InetAddress.getByName("255.255.255.255");
            DatagramPacket packet = new DatagramPacket(data, data.length, broadcast, udpPort);

            while (running) {
                try {
                    socket.send(packet);
                } catch (Exception e) {
                    System.err.println("Broadcast send failed: " + e.getMessage());
                }
                Thread.sleep(intervalMs);
            }
        } catch (Exception e) {
            System.err.println("DiscoveryBroadcaster error: " + e.getMessage());
        }
    }
}
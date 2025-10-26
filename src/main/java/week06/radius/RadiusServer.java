package week06.radius;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.HashMap;
import java.util.Map;

public class RadiusServer {
    private final int port;
    private final Map<String, String> users = new HashMap<>();

    public RadiusServer(int port) {
        this.port = port;
        users.put("alice", "alicepass");
        users.put("bob", "bobpass");
    }

    public void start() throws Exception {
        DatagramSocket socket = new DatagramSocket(port);
        System.out.println("RadiusServer listening on UDP port " + port);
        byte[] buf = new byte[2048];
        while (true) {
            DatagramPacket packet = new DatagramPacket(buf, buf.length);
            socket.receive(packet);
            String received = new String(packet.getData(), 0, packet.getLength());
            System.out.println("Received: " + received + " from " + packet.getAddress());
            String response = "ACCESS_REJECT";
            try {
                String[] parts = received.split(":", 3);
                if (parts.length == 3 && "ACCESS_REQUEST".equals(parts[0])) {
                    String u = parts[1];
                    String p = parts[2];
                    if (users.containsKey(u) && users.get(u).equals(p)) {
                        response = "ACCESS_ACCEPT";
                    } else {
                        response = "ACCESS_REJECT";
                    }
                }
            } catch (Exception ex) {
                response = "ACCESS_REJECT";
            }
            byte[] resp = response.getBytes();
            DatagramPacket respPacket = new DatagramPacket(resp, resp.length, packet.getAddress(), packet.getPort());
            socket.send(respPacket);
        }
    }

    public static void main(String[] args) throws Exception {
        int port = 1812;
        RadiusServer server = new RadiusServer(port);
        server.start();
    }
}

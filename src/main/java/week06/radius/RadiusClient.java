package week06.radius;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Scanner;

public class RadiusClient {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("RADIUS Server host (default localhost): ");
        String host = sc.nextLine().trim();
        if (host.isEmpty()) host = "127.0.0.1";
        System.out.print("Username: ");
        String user = sc.nextLine().trim();
        System.out.print("Password: ");
        String pass = sc.nextLine().trim();

        int serverPort = 1812;
        InetAddress addr = InetAddress.getByName(host);
        DatagramSocket socket = new DatagramSocket();
        String req = "ACCESS_REQUEST:" + user + ":" + pass;
        byte[] data = req.getBytes();
        DatagramPacket p = new DatagramPacket(data, data.length, addr, serverPort);
        socket.send(p);
        byte[] buf = new byte[1024];
        DatagramPacket resp = new DatagramPacket(buf, buf.length);
        socket.setSoTimeout(5000);
        try {
            socket.receive(resp);
            String r = new String(resp.getData(), 0, resp.getLength());
            System.out.println("Server response: " + r);
        } catch (Exception ex) {
            System.out.println("No response from server.");
        }
        socket.close();
    }
}

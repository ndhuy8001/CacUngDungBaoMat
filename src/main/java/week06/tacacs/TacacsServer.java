package week06.tacacs;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;

public class TacacsServer {
    private int port;
    private HashMap<String,String> users = new HashMap<>();

    public TacacsServer(int port) {
        this.port = port;
        users.put("admin", "admin123");
        users.put("guest", "guest");
    }

    public void start() throws IOException {
        ServerSocket ss = new ServerSocket(port);
        System.out.println("TacacsServer (sim) listening on TCP port " + port);
        while (true) {
            Socket s = ss.accept();
            new Thread(() -> handle(s)).start();
        }
    }

    private void handle(Socket s) {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
             BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(s.getOutputStream()))) {
            String line = br.readLine();
            System.out.println("Received: " + line + " from " + s.getRemoteSocketAddress());
            String resp = "AUTH_REJECT";
            if (line != null && line.startsWith("AUTH:")) {
                String[] p = line.split(":", 3);
                if (p.length == 3) {
                    String u = p[1], pw = p[2];
                    if (users.containsKey(u) && users.get(u).equals(pw)) resp = "AUTH_ACCEPT";
                }
            }
            bw.write(resp + "\n");
            bw.flush();
        } catch (IOException ex) {
            ex.printStackTrace();
        } finally {
            try { s.close(); } catch (IOException ignored) {}
        }
    }

    public static void main(String[] args) throws IOException {
        int port = 4949; // choose >1024 by default to avoid permission issues
        TacacsServer srv = new TacacsServer(port);
        srv.start();
    }
}

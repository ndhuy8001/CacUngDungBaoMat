package week06.tacacs;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class TacacsClient {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("TACACS Server host (default localhost): ");
        String host = sc.nextLine().trim();
        if (host.isEmpty()) host = "127.0.0.1";
        System.out.print("Username: ");
        String user = sc.nextLine();
        System.out.print("Password: ");
        String pass = sc.nextLine();

        int port = 4949;
        try (Socket s = new Socket(host, port);
             BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(s.getOutputStream()));
             BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()))) {

            bw.write("AUTH:" + user + ":" + pass + "\n");
            bw.flush();
            String resp = br.readLine();
            System.out.println("Server response: " + resp);
        } catch (Exception ex) {
            System.out.println("Error connecting: " + ex.getMessage());
        }
    }
}

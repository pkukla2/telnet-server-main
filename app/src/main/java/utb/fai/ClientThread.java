package utb.fai;

import java.io.*;
import java.net.*;

public class ClientThread extends Thread {

    private Socket clientSocket;

    public ClientThread(Socket clientSocket) {
        this.clientSocket = clientSocket;
    }

    @Override
    public void run() {
        String clientInfo = clientSocket.getRemoteSocketAddress() != null
                ? clientSocket.getRemoteSocketAddress().toString()
                : clientSocket.toString();

        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             BufferedWriter out = new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream()))) {

            String line;
            while ((line = in.readLine()) != null) {
                System.out.println("[" + clientInfo + "] -> " + line);

                out.write(line + "\r\n");
                out.flush();
            }

        } catch (IOException e) {
            System.err.println("chyba pripojeni s " + clientInfo + ": " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException ignored) {
            }
            System.out.println("Spojeni ukonceno " + clientInfo);
        }
    }
}

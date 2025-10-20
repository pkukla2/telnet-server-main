package utb.fai;

import java.net.ServerSocket;
import java.net.Socket;
import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class App {

    public static void main(String[] args) {
        int port = 12345;
        int max_threads = 10;    

        if (args.length >= 1) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {
                System.err.println("Neplatny argument portu, bude pouzit vychozi " + port);
            }
        }
        if (args.length >= 2) {
            try {
                max_threads = Integer.parseInt(args[1]);
            } catch (NumberFormatException ignored) {
                System.err.println("Neplatny maxThreads argument, bude pouzit vychozi " + max_threads);
            }
        }
        
        ServerSocket serverSocket;
        ThreadPoolExecutor executor = null;

        try {
            serverSocket = new ServerSocket(port);
            System.out.println("Echo server na portu " + port + ". maxThreads=" + max_threads);

            if (max_threads > 0) {
                executor = (ThreadPoolExecutor) Executors.newFixedThreadPool(max_threads);
                System.out.println("Pouzit ThreadPoolExecutor s " + max_threads + " threads.");
            }

            while (true) {
                Socket client = serverSocket.accept();
                if (executor != null) {
                    executor.execute(new ClientThread(client));
                } else {
                    new ClientThread(client).start();
                }
            }

        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        } finally {
            if (executor != null) {
                executor.shutdown();
                try {
                    if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                        executor.shutdownNow();
                    }
                } catch (InterruptedException ignored) {
                    executor.shutdownNow();
                }
            }
        }
    }
}

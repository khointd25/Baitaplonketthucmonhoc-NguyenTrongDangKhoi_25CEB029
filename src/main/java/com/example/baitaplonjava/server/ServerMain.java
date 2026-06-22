package com.example.baitaplonjava.server;

import com.example.baitaplonjava.util.ConfigLoader;
import com.example.baitaplonjava.server.db.DatabaseHelper;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Lớp chính khởi động TCP/IP Socket Server
 */
public class ServerMain {
    private static int port;
    private static int maxClients;
    private static ExecutorService threadPool;

    static {
        // Tải cấu hình port và giới hạn kết nối
        port = ConfigLoader.getServerPropInt("server.port", 9999);
        maxClients = ConfigLoader.getServerPropInt("server.max.clients", 10);
        threadPool = Executors.newFixedThreadPool(maxClients);
    }

    public static void main(String[] args) {
        System.out.println("[SERVER] Đang khởi động...");
        
        // Khởi tạo và gieo dữ liệu SQLite CSDL
        DatabaseHelper.initDatabase();

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("[SERVER] Đang chạy tại cổng " + port + "...");
            System.out.println("[SERVER] Hỗ trợ tối đa " + maxClients + " kết nối đồng thời.");

            while (!serverSocket.isClosed()) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("[SERVER] Client mới kết nối từ: " + clientSocket.getRemoteSocketAddress());
                    
                    // Phân phối Client cho ThreadPool xử lý song song
                    threadPool.execute(new ClientHandler(clientSocket));
                } catch (IOException e) {
                    System.err.println("[SERVER] Lỗi chấp nhận kết nối Client: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("[SERVER] Lỗi khởi động Server Socket: " + e.getMessage());
            e.printStackTrace();
        } finally {
            threadPool.shutdown();
            System.out.println("[SERVER] Đã dừng.");
        }
    }
}

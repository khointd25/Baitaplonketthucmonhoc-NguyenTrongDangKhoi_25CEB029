package com.example.baitaplonjava.client.service;

import com.example.baitaplonjava.util.ConfigLoader;
import com.example.baitaplonjava.model.Request;
import com.example.baitaplonjava.model.Response;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * Dịch vụ kết nối và giao tiếp Socket TCP/IP phía Client
 */
public class ClientService {
    private static ClientService instance;
    private Socket socket;
    private ObjectOutputStream oos;
    private ObjectInputStream ois;
    
    private final String host;
    private final int port;

    private ClientService() {
        host = ConfigLoader.getClientProp("server.host", "localhost");
        port = ConfigLoader.getClientPropInt("server.port", 9999);
    }

    public static synchronized ClientService getInstance() {
        if (instance == null) {
            instance = new ClientService();
        }
        return instance;
    }

    /**
     * Kết nối đến Server Socket
     */
    public synchronized boolean connect() {
        if (socket != null && !socket.isClosed()) {
            return true;
        }
        try {
            System.out.println("[ClientService] Đang kết nối tới Server " + host + ":" + port + "...");
            socket = new Socket(host, port);
            oos = new ObjectOutputStream(socket.getOutputStream());
            ois = new ObjectInputStream(socket.getInputStream());
            System.out.println("[ClientService] Kết nối thành công.");
            return true;
        } catch (Exception e) {
            System.err.println("[ClientService] Lỗi kết nối tới Server: " + e.getMessage());
            disconnect();
            return false;
        }
    }

    /**
     * Ngắt kết nối
     */
    public synchronized void disconnect() {
        try {
            if (ois != null) ois.close();
            if (oos != null) oos.close();
            if (socket != null) socket.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            ois = null;
            oos = null;
            socket = null;
        }
    }

    /**
     * Gửi yêu cầu đồng bộ đến Server và đợi nhận kết quả phản hồi
     */
    public synchronized Response sendRequest(Request req) {
        if (!connect()) {
            return new Response(false, "Không thể kết nối đến máy chủ. Vui lòng kiểm tra lại Server.");
        }
        try {
            // Gửi request
            oos.writeObject(req);
            oos.flush();
            
            // Đọc response
            Object obj = ois.readObject();
            if (obj instanceof Response) {
                return (Response) obj;
            }
            return new Response(false, "Phản hồi từ Server không đúng định dạng.");
        } catch (Exception e) {
            System.err.println("[ClientService] Lỗi gửi/nhận dữ liệu qua Socket: " + e.getMessage());
            disconnect(); // Reset kết nối bị hỏng
            return new Response(false, "Mất kết nối với máy chủ: " + e.getMessage());
        }
    }
}

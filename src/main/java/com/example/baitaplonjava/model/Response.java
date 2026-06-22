package com.example.baitaplonjava.model;

import java.io.Serializable;

/**
 * Đối tượng phản hồi (Response DTO) gửi từ Server về Client
 */
public class Response implements Serializable {
    private static final long serialVersionUID = 1L;

    private boolean success;   // Trạng thái thành công hay thất bại
    private String message;     // Tin nhắn phản hồi (nếu có)
    private Object data;        // Dữ liệu trả về từ Server

    public Response() {}

    public Response(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public Response(boolean success, String message, Object data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }
}

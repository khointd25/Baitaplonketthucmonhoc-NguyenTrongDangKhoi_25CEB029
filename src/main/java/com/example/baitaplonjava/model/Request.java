package com.example.baitaplonjava.model;

import java.io.Serializable;

/**
 * Đối tượng yêu cầu (Request DTO) gửi từ Client lên Server
 */
public class Request implements Serializable {
    private static final long serialVersionUID = 1L;

    private String action;      // Hành động: "LOGIN", "GET_TRANSACTIONS", etc.
    private Object data;        // Dữ liệu đính kèm (có thể là Model, String, Map, v.v.)
    private String sessionToken;// Token phiên làm việc (ở đây đơn giản là username để xác thực)

    public Request() {}

    public Request(String action, Object data) {
        this.action = action;
        this.data = data;
    }

    public Request(String action, Object data, String sessionToken) {
        this.action = action;
        this.data = data;
        this.sessionToken = sessionToken;
    }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }

    public String getSessionToken() { return sessionToken; }
    public void setSessionToken(String sessionToken) { this.sessionToken = sessionToken; }
}

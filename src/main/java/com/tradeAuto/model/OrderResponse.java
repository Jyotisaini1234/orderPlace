package com.tradeAuto.model;
import com.fasterxml.jackson.annotation.JsonProperty;

public class OrderResponse {
    
    @JsonProperty("status")
    private String status;
    
    @JsonProperty("message")
    private String message;
    
    @JsonProperty("errorcode")
    private String errorcode;
    
    @JsonProperty("uniqueorderid")
    private String uniqueorderid;
    
    private String clientcode;

    public OrderResponse() {}

    public OrderResponse(String status, String message, String errorcode, String uniqueorderid) {
        this.status = status;
        this.message = message;
        this.errorcode = errorcode;
        this.uniqueorderid = uniqueorderid;
    }
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getErrorcode() {
        return errorcode;
    }

    public void setErrorcode(String errorcode) {
        this.errorcode = errorcode;
    }

    public String getUniqueorderid() {
        return uniqueorderid;
    }

    public void setUniqueorderid(String uniqueorderid) {
        this.uniqueorderid = uniqueorderid;
    }

    public String getClientcode() {
        return clientcode;
    }

    public void setClientcode(String clientcode) {
        this.clientcode = clientcode;
    }

    public boolean isSuccess() {
        return "SUCCESS".equalsIgnoreCase(status);
    }

    public boolean isFailure() {
        return "FAILURE".equalsIgnoreCase(status) || "ERROR".equalsIgnoreCase(status);
    }

    @Override
    public String toString() {
        return "OrderResponse{" +
                "status='" + status + '\'' +
                ", message='" + message + '\'' +
                ", errorcode='" + errorcode + '\'' +
                ", uniqueorderid='" + uniqueorderid + '\'' +
                ", clientcode='" + clientcode + '\'' +
                '}';
    }
}
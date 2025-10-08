package com.tradeAuto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CancelOrderRequest {
    
    @JsonProperty("clientcode")
    private String clientcode;
    
    @JsonProperty("uniqueorderid")
    private String uniqueorderid;

    // Constructors
    public CancelOrderRequest() {}

    public CancelOrderRequest(String clientcode, String uniqueorderid) {
        this.clientcode = clientcode;
        this.uniqueorderid = uniqueorderid;
    }

    // Getters and Setters
    public String getClientcode() {
        return clientcode;
    }

    public void setClientcode(String clientcode) {
        this.clientcode = clientcode;
    }

    public String getUniqueorderid() {
        return uniqueorderid;
    }

    public void setUniqueorderid(String uniqueorderid) {
        this.uniqueorderid = uniqueorderid;
    }
}
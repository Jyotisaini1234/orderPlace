package com.broker.model;

// import com.fasterxml.jackson.annotation.JsonProperty;

// public class CancelOrderResponse {
    
//     @JsonProperty("status")
//     private String status;
    
//     @JsonProperty("message")
//     private String message;
    
//     @JsonProperty("errorcode")
//     private String errorcode;
    
//     @JsonProperty("clientcode")
//     private String clientcode;
    
//     @JsonProperty("uniqueorderid")
//     private String uniqueorderid;

//     // Constructors
//     public CancelOrderResponse() {}

//     // Getters and Setters
//     public String getStatus() {
//         return status;
//     }

//     public void setStatus(String status) {
//         this.status = status;
//     }

//     public String getMessage() {
//         return message;
//     }

//     public void setMessage(String message) {
//         this.message = message;
//     }

//     public String getErrorcode() {
//         return errorcode;
//     }

//     public void setErrorcode(String errorcode) {
//         this.errorcode = errorcode;
//     }

//     public String getClientcode() {
//         return clientcode;
//     }

//     public void setClientcode(String clientcode) {
//         this.clientcode = clientcode;
//     }

//     public String getUniqueorderid() {
//         return uniqueorderid;
//     }

//     public void setUniqueorderid(String uniqueorderid) {
//         this.uniqueorderid = uniqueorderid;
//     }
// }



import com.fasterxml.jackson.annotation.JsonProperty;

public class CancelOrderResponse {
    
    @JsonProperty("status")
    private String status;
    
    @JsonProperty("message")
    private String message;
    
    @JsonProperty("errorcode")
    private String errorcode;
    
    @JsonProperty("clientcode")
    private String clientcode;
    
    @JsonProperty("uniqueorderid")
    private String uniqueorderid;

    // Constructors
    public CancelOrderResponse() {}

    // Getters and Setters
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


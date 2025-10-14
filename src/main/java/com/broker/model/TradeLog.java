package com.broker.model;

// import java.time.LocalDateTime;
// import org.springframework.data.annotation.Id;
// import org.springframework.data.mongodb.core.mapping.Document;

// @Document(collection = "trade_logs")
// public class TradeLog {

//     @Id
//     private String id;
    
//     private String masterClient;
//     private String replicatedClient;
//     private String exchange;
//     private Integer symbolToken;
//     private String buyOrSell;
//     private String orderType;
//     private Integer quantity;
//     private Double price;
//     private String uniqueOrderId;
//     private String status;
//     private String message;
//     private String errorCode;
//     private LocalDateTime timestamp;

//     // Constructors
//     public TradeLog() {
//         this.timestamp = LocalDateTime.now();
//     }

//     // Getters and Setters
//     public String getId() {
//         return id;
//     }

//     public void setId(String id) {
//         this.id = id;
//     }

//     public String getMasterClient() {
//         return masterClient;
//     }

//     public void setMasterClient(String masterClient) {
//         this.masterClient = masterClient;
//     }

//     public String getReplicatedClient() {
//         return replicatedClient;
//     }

//     public void setReplicatedClient(String replicatedClient) {
//         this.replicatedClient = replicatedClient;
//     }

//     public String getExchange() {
//         return exchange;
//     }

//     public void setExchange(String exchange) {
//         this.exchange = exchange;
//     }

//     public Integer getSymbolToken() {
//         return symbolToken;
//     }

//     public void setSymbolToken(Integer symbolToken) {
//         this.symbolToken = symbolToken;
//     }

//     public String getBuyOrSell() {
//         return buyOrSell;
//     }

//     public void setBuyOrSell(String buyOrSell) {
//         this.buyOrSell = buyOrSell;
//     }

//     public String getOrderType() {
//         return orderType;
//     }

//     public void setOrderType(String orderType) {
//         this.orderType = orderType;
//     }

//     public Integer getQuantity() {
//         return quantity;
//     }

//     public void setQuantity(Integer quantity) {
//         this.quantity = quantity;
//     }

//     public Double getPrice() {
//         return price;
//     }

//     public void setPrice(Double price) {
//         this.price = price;
//     }

//     public String getUniqueOrderId() {
//         return uniqueOrderId;
//     }

//     public void setUniqueOrderId(String uniqueOrderId) {
//         this.uniqueOrderId = uniqueOrderId;
//     }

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

//     public String getErrorCode() {
//         return errorCode;
//     }

//     public void setErrorCode(String errorCode) {
//         this.errorCode = errorCode;
//     }

//     public LocalDateTime getTimestamp() {
//         return timestamp;
//     }

//     public void setTimestamp(LocalDateTime timestamp) {
//         this.timestamp = timestamp;
//     }
// }


import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "trade_logs")
public class TradeLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "master_client", nullable = false, length = 50)
    private String masterClient;
    
    @Column(name = "replicated_client", nullable = false, length = 50)
    private String replicatedClient;
    
    @Column(name = "exchange", length = 20)
    private String exchange;
    
    @Column(name = "symbol_token")
    private Integer symbolToken;
    
    @Column(name = "buy_or_sell", length = 10)
    private String buyOrSell;
    
    @Column(name = "order_type", length = 20)
    private String orderType;
    
    @Column(name = "quantity")
    private Integer quantity;
    
    @Column(name = "price")
    private Double price;
    
    @Column(name = "unique_order_id", length = 100)
    private String uniqueOrderId; 
    
    @Column(name = "status", length = 20)
    private String status; 
    
    @Column(name = "message", length = 500)
    private String message;
    
    @Column(name = "error_code", length = 50)
    private String errorCode;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public TradeLog() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMasterClient() {
        return masterClient;
    }

    public void setMasterClient(String masterClient) {
        this.masterClient = masterClient;
    }

    public String getReplicatedClient() {
        return replicatedClient;
    }

    public void setReplicatedClient(String replicatedClient) {
        this.replicatedClient = replicatedClient;
    }

    public String getExchange() {
        return exchange;
    }

    public void setExchange(String exchange) {
        this.exchange = exchange;
    }

    public Integer getSymbolToken() {
        return symbolToken;
    }

    public void setSymbolToken(Integer symbolToken) {
        this.symbolToken = symbolToken;
    }

    public String getBuyOrSell() {
        return buyOrSell;
    }

    public void setBuyOrSell(String buyOrSell) {
        this.buyOrSell = buyOrSell;
    }

    public String getOrderType() {
        return orderType;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getUniqueOrderId() {
        return uniqueOrderId;
    }

    public void setUniqueOrderId(String uniqueOrderId) {
        this.uniqueOrderId = uniqueOrderId;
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

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "TradeLog{" +
                "id=" + id +
                ", masterClient='" + masterClient + '\'' +
                ", replicatedClient='" + replicatedClient + '\'' +
                ", exchange='" + exchange + '\'' +
                ", symbolToken=" + symbolToken +
                ", buyOrSell='" + buyOrSell + '\'' +
                ", quantity=" + quantity +
                ", price=" + price +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}

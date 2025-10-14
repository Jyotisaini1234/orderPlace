package com.broker.model;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "client_mappings")
public class ClientMapping {

    @Id
    private String id;
    
    private String masterClient;
    private List<String> followerClients;
    private boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public ClientMapping() {
    }

    public ClientMapping(String masterClient, List<String> followerClients, boolean isActive) {
        this.masterClient = masterClient;
        this.followerClients = followerClients;
        this.isActive = isActive;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMasterClient() {
        return masterClient;
    }

    public void setMasterClient(String masterClient) {
        this.masterClient = masterClient;
    }

    public List<String> getFollowerClients() {
        return followerClients;
    }

    public void setFollowerClients(List<String> followerClients) {
        this.followerClients = followerClients;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}


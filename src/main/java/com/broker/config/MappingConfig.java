package com.broker.config;

import java.util.ArrayList;
import java.util.List;

public class MappingConfig {
    private String masterClient;
    private List<String> followerClients;
    private boolean enabled;
    private double copyRatio;

    // Constructors
    public MappingConfig() {
        this.followerClients = new ArrayList<>();
        this.enabled = true;
        this.copyRatio = 1.0;
    }

    public MappingConfig(String masterClient, List<String> followerClients) {
        this.masterClient = masterClient;
        this.followerClients = followerClients != null ? followerClients : new ArrayList<>();
        this.enabled = true;
        this.copyRatio = 1.0;
    }

    public MappingConfig(String masterClient, List<String> followerClients, boolean enabled, double copyRatio) {
        this.masterClient = masterClient;
        this.followerClients = followerClients != null ? followerClients : new ArrayList<>();
        this.enabled = enabled;
        this.copyRatio = copyRatio;
    }

    // Getters and Setters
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

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public double getCopyRatio() {
        return copyRatio;
    }

    public void setCopyRatio(double copyRatio) {
        this.copyRatio = copyRatio;
    }

    // Helper methods
    public void addFollowerClient(String followerClient) {
        if (!this.followerClients.contains(followerClient)) {
            this.followerClients.add(followerClient);
        }
    }

    public void removeFollowerClient(String followerClient) {
        this.followerClients.remove(followerClient);
    }

    @Override
    public String toString() {
        return "MappingConfig{" +
                "masterClient='" + masterClient + '\'' +
                ", followerClients=" + followerClients +
                ", enabled=" + enabled +
                ", copyRatio=" + copyRatio +
                '}';
    }
}
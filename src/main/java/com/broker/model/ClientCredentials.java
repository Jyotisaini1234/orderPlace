package com.broker.model;

// import java.time.LocalDateTime;

// import org.springframework.data.annotation.Id;
// import org.springframework.data.mongodb.core.mapping.Document;
// import org.springframework.data.mongodb.core.mapping.Field;

// @Document(collection = "client_credentials")
// public class ClientCredentials {
    
//     @Id
//     private String id;
    
//     @Field("client_code")
//     private String clientCode;
    
//     @Field("user_id")
//     private String userId;
    
//     @Field("password")
//     private String password;
    
//     @Field("api_key")
//     private String apiKey;
    
//     @Field("authorization")
//     private String authorization;
    
//     @Field("totp_secret")
//     private String totpSecret;
    
//     @Field("totp_token")
//     private String totpToken;
    
//     @Field("two_fa")
//     private String twoFa;
    
//     @Field("is_active")
//     private boolean isActive;
    
//     @Field("is_master")
//     private boolean isMaster;
    
//     @Field("last_login")
//     private LocalDateTime lastLogin;
    
//     @Field("token_expiry")
//     private LocalDateTime tokenExpiry;
    
//     @Field("created_at")
//     private LocalDateTime createdAt;
    
//     @Field("updated_at")
//     private LocalDateTime updatedAt;

//     public ClientCredentials() {
//         this.createdAt = LocalDateTime.now();
//         this.updatedAt = LocalDateTime.now();
//         this.isActive = true;
//     }

//     // Getters and Setters
//     public String getId() { return id; }
//     public void setId(String id) { this.id = id; }
    
//     public String getClientCode() { return clientCode; }
//     public void setClientCode(String clientCode) { this.clientCode = clientCode; }
    
//     public String getUserId() { return userId; }
//     public void setUserId(String userId) { this.userId = userId; }
    
//     public String getPassword() { return password; }
//     public void setPassword(String password) { this.password = password; }
    
//     public String getApiKey() { return apiKey; }
//     public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    
//     public String getAuthorization() { return authorization; }
//     public void setAuthorization(String authorization) { this.authorization = authorization; }
    
//     public String getTotpSecret() { return totpSecret; }
//     public void setTotpSecret(String totpSecret) { this.totpSecret = totpSecret; }
    
//     public String getTotpToken() { return totpToken; }
//     public void setTotpToken(String totpToken) { this.totpToken = totpToken; }
    
//     public String getTwoFa() { return twoFa; }
//     public void setTwoFa(String twoFa) { this.twoFa = twoFa; }
    
//     public boolean isActive() { return isActive; }
//     public void setActive(boolean active) { isActive = active; }
    
//     public boolean isMaster() { return isMaster; }
//     public void setMaster(boolean master) { isMaster = master; }
    
//     public LocalDateTime getLastLogin() { return lastLogin; }
//     public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }
    
//     public LocalDateTime getTokenExpiry() { return tokenExpiry; }
//     public void setTokenExpiry(LocalDateTime tokenExpiry) { this.tokenExpiry = tokenExpiry; }
    
//     public LocalDateTime getCreatedAt() { return createdAt; }
//     public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
//     public LocalDateTime getUpdatedAt() { return updatedAt; }
//     public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
// }



import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Document(collection = "client_credentials")
public class ClientCredentials {
    
    @Id
    private String id;
    
    @Field("client_code")
    private String clientCode;
    
    @Field("user_id")
    private String userId;
    
    @Field("password")
    private String password;
    
    @Field("api_key")
    private String apiKey;
    
    @Field("authorization")
    private String authorization;
    
    @Field("totp_secret")
    private String totpSecret;
    
    @Field("totp_token")
    private String totpToken;
    
    @Field("two_fa")
    private String twoFa;
    
    @Field("is_active")
    private boolean isActive;
    
    @Field("is_master")
    private boolean isMaster;
    
    @Field("last_login")
    private LocalDateTime lastLogin;
    
    @Field("token_expiry")
    private LocalDateTime tokenExpiry;
    
    @Field("created_at")
    private LocalDateTime createdAt;
    
    @Field("updated_at")
    private LocalDateTime updatedAt;

    public ClientCredentials() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.isActive = true;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getClientCode() { return clientCode; }
    public void setClientCode(String clientCode) { this.clientCode = clientCode; }
    
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    
    public String getAuthorization() { return authorization; }
    public void setAuthorization(String authorization) { this.authorization = authorization; }
    
    public String getTotpSecret() { return totpSecret; }
    public void setTotpSecret(String totpSecret) { this.totpSecret = totpSecret; }
    
    public String getTotpToken() { return totpToken; }
    public void setTotpToken(String totpToken) { this.totpToken = totpToken; }
    
    public String getTwoFa() { return twoFa; }
    public void setTwoFa(String twoFa) { this.twoFa = twoFa; }
    
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    
    public boolean isMaster() { return isMaster; }
    public void setMaster(boolean master) { isMaster = master; }
    
    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }
    
    public LocalDateTime getTokenExpiry() { return tokenExpiry; }
    public void setTokenExpiry(LocalDateTime tokenExpiry) { this.tokenExpiry = tokenExpiry; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

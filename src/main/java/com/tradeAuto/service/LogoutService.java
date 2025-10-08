package com.tradeAuto.service;

import com.tradeAuto.model.ClientCredentials;
import com.tradeAuto.repository.ClientCredentialsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class LogoutService {

    private static final Logger logger = LoggerFactory.getLogger(LogoutService.class);

    @Autowired
    private ClientCredentialsRepository credentialsRepository;

    @Value("${motilal.api.base-url}")
    private String baseUrl;

    @Value("${motilal.api.client-local-ip}")
    private String clientLocalIp;

    @Value("${motilal.api.client-public-ip}")
    private String clientPublicIp;

    @Value("${motilal.api.mac-address}")
    private String macAddress;

    @Value("${motilal.api.source-id:WEB}")
    private String sourceId;

    private final RestTemplate restTemplate;

    public LogoutService() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * Logout a single client from Motilal API and clear local token
     */
    public boolean logoutClient(String clientCode) {
        try {
            ClientCredentials credentials = credentialsRepository.findByClientCode(clientCode)
                .orElseThrow(() -> new RuntimeException("Client not found: " + clientCode));

            // Call Motilal logout API
            boolean apiLogoutSuccess = callMotilalLogoutApi(credentials);

            // Clear local token regardless of API response
            clearClientToken(credentials);

            if (apiLogoutSuccess) {
                logger.info("✓ Successfully logged out client: {}", clientCode);
                return true;
            } else {
                logger.warn("⚠ API logout failed but local token cleared for: {}", clientCode);
                return false;
            }

        } catch (Exception e) {
            logger.error("✗ Logout error for client: {}", clientCode, e);
            return false;
        }
    }

    /**
     * Logout all active clients
     */
    public Map<String, Boolean> logoutAllClients() {
        Map<String, Boolean> results = new HashMap<>();
        
        logger.info("====== LOGGING OUT ALL CLIENTS ======");
        
        var allClients = credentialsRepository.findAllActiveClients();
        logger.info("Found {} active clients to logout", allClients.size());
        
        for (ClientCredentials client : allClients) {
            try {
                logger.info("Logging out: {}", client.getClientCode());
                boolean success = logoutClient(client.getClientCode());
                results.put(client.getClientCode(), success);
                
                Thread.sleep(500); // Small delay between requests
                
            } catch (Exception e) {
                logger.error("Failed to logout: {}", client.getClientCode(), e);
                results.put(client.getClientCode(), false);
            }
        }
        
        long successCount = results.values().stream().filter(Boolean::booleanValue).count();
        logger.info("Logout Summary - Success: {}/{}", successCount, results.size());
        
        return results;
    }

    /**
     * Call Motilal's logout API endpoint
     */
    private boolean callMotilalLogoutApi(ClientCredentials credentials) {
        try {
            String url = baseUrl + "/rest/logout/v1/user";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Accept", "application/json");
            headers.set("User-Agent", "MOSL/V.1.1.0");
            headers.set("Authorization", credentials.getAuthorization());
            headers.set("ApiKey", credentials.getApiKey());
            headers.set("ClientLocalIp", clientLocalIp);
            headers.set("ClientPublicIp", clientPublicIp);
            headers.set("MacAddress", macAddress);
            headers.set("SourceId", sourceId);

            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("clientcode", credentials.getClientCode());
            
            HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(requestBody, headers);
            
            logger.debug("Calling logout API for: {}", credentials.getClientCode());
            
            ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.POST, requestEntity, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                logger.debug("Logout API response: {}", response.getBody());
                return true;
            }
            
            return false;

        } catch (Exception e) {
            logger.error("Logout API call failed for: {}", credentials.getClientCode(), e);
            return false;
        }
    }

    /**
     * Clear client's authentication token locally
     */
    private void clearClientToken(ClientCredentials credentials) {
        credentials.setAuthorization(null);
        credentials.setTokenExpiry(null);
        credentials.setTotpToken(null);
        credentials.setUpdatedAt(LocalDateTime.now());
        credentialsRepository.save(credentials);
        logger.info("✓ Cleared local token for: {}", credentials.getClientCode());
    }

    /**
     * Check if a client's token is still valid
     */
    public boolean isClientAuthenticated(String clientCode) {
        try {
            ClientCredentials credentials = credentialsRepository.findByClientCode(clientCode)
                .orElse(null);
            
            if (credentials == null || !credentials.isActive()) {
                return false;
            }
            
            // Check if token exists and hasn't expired
            return credentials.getAuthorization() != null 
                && credentials.getTokenExpiry() != null
                && credentials.getTokenExpiry().isAfter(LocalDateTime.now());
                
        } catch (Exception e) {
            logger.error("Error checking authentication for: {}", clientCode, e);
            return false;
        }
    }

    /**
     * Get authentication status for all clients
     */
    public Map<String, Map<String, Object>> getAllClientsStatus() {
        Map<String, Map<String, Object>> statusMap = new HashMap<>();
        
        var allClients = credentialsRepository.findAll();
        
        for (ClientCredentials client : allClients) {
            Map<String, Object> status = new HashMap<>();
            status.put("isActive", client.isActive());
            status.put("isMaster", client.isMaster());
            status.put("isAuthenticated", isClientAuthenticated(client.getClientCode()));
            status.put("lastLogin", client.getLastLogin());
            status.put("tokenExpiry", client.getTokenExpiry());
            
            statusMap.put(client.getClientCode(), status);
        }
        
        return statusMap;
    }
}
package com.tradeAuto.Controller;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tradeAuto.model.ClientCredentials;
import com.tradeAuto.repository.ClientCredentialsRepository;
import com.tradeAuto.service.MotilalAuthenticationService;
import com.tradeAuto.service.TotpService;

@RestController
@RequestMapping("/api/client")
@CrossOrigin(origins = "http://localhost:3000")
public class ClientManagementController {

    @Autowired
    private ClientCredentialsRepository credentialsRepository;

    @Autowired
    private MotilalAuthenticationService authService;

    @Autowired
    private TotpService totpService;

    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> addClient(@RequestBody ClientCredentials credentials) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (credentialsRepository.existsByClientCode(credentials.getClientCode())) {
                response.put("status", "ERROR");
                response.put("message", "Client already exists");
                return ResponseEntity.badRequest().body(response);
            }
            
            credentials.setCreatedAt(java.time.LocalDateTime.now());
            credentials.setUpdatedAt(java.time.LocalDateTime.now());
            
            ClientCredentials saved = credentialsRepository.save(credentials);
            response.put("status", "SUCCESS");
            response.put("message", "Client added successfully");
            response.put("data", formatClientResponse(saved));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> listAllClients() {
        Map<String, Object> response = new HashMap<>();
        List<ClientCredentials> clients = credentialsRepository.findAll();
        
        Map<String, Map<String, Object>> clientsMap = new HashMap<>();
        for (ClientCredentials client : clients) {
            clientsMap.put(client.getClientCode(), formatClientResponse(client));
        }
        
        response.put("status", "SUCCESS");
        response.put("total", clients.size());
        response.put("clients", clientsMap);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/active")
    public ResponseEntity<Map<String, Object>> listActiveClients() {
        Map<String, Object> response = new HashMap<>();
        List<ClientCredentials> clients = credentialsRepository.findAllActiveClients();
        
        Map<String, Map<String, Object>> clientsMap = new HashMap<>();
        for (ClientCredentials client : clients) {
            clientsMap.put(client.getClientCode(), formatClientResponse(client));
        }
        
        response.put("status", "SUCCESS");
        response.put("total", clients.size());
        response.put("clients", clientsMap);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/details/{clientCode}")
    public ResponseEntity<Map<String, Object>> getClientDetails(@PathVariable String clientCode) {
        Map<String, Object> response = new HashMap<>();
        try {
            ClientCredentials client = credentialsRepository.findByClientCode(clientCode)
                .orElseThrow(() -> new RuntimeException("Client not found"));
            
            response.put("status", "SUCCESS");
            response.put("data", formatClientResponse(client));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/authenticate/{clientCode}")
    public ResponseEntity<Map<String, Object>> authenticateClient(@PathVariable String clientCode) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = authService.authenticateClient(clientCode);
            response.put("status", success ? "SUCCESS" : "FAILED");
            response.put("message", success ? "Authentication successful" : "Authentication failed");
            
            // Add current TOTP to response
            ClientCredentials client = credentialsRepository.findByClientCode(clientCode)
                .orElseThrow(() -> new RuntimeException("Client not found"));
            
            if (client.getTotpSecret() != null && !client.getTotpSecret().isEmpty()) {
                String currentTotp = totpService.generateTotp(client.getTotpSecret());
                int remainingSeconds = totpService.getRemainingSeconds();
                
                Map<String, Object> totpInfo = new HashMap<>();
                totpInfo.put("current_totp", currentTotp);
                totpInfo.put("expires_in_seconds", remainingSeconds);
                response.put("totp_info", totpInfo);
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/authenticate-all")
    public ResponseEntity<Map<String, Object>> authenticateAllClients() {
        Map<String, Object> response = new HashMap<>();
        try {
            authService.authenticateAllClients();
            response.put("status", "SUCCESS");
            response.put("message", "All clients authenticated");
            
            List<ClientCredentials> clients = credentialsRepository.findAllActiveClients();
            Map<String, Map<String, Object>> totpInfoMap = new HashMap<>();
            
            for (ClientCredentials client : clients) {
                if (client.getTotpSecret() != null && !client.getTotpSecret().isEmpty()) {
                    String currentTotp = totpService.generateTotp(client.getTotpSecret());
                    int remainingSeconds = totpService.getRemainingSeconds();
                    
                    Map<String, Object> totpInfo = new HashMap<>();
                    totpInfo.put("current_totp", currentTotp);
                    totpInfo.put("expires_in_seconds", remainingSeconds);
                    totpInfoMap.put(client.getClientCode(), totpInfo);
                }
            }
            
            if (!totpInfoMap.isEmpty()) {
                response.put("totp_info", totpInfoMap);
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/update/{clientCode}")
    public ResponseEntity<Map<String, Object>> updateClient(
            @PathVariable String clientCode,
            @RequestBody ClientCredentials updatedCredentials) {
        Map<String, Object> response = new HashMap<>();
        try {
            ClientCredentials existing = credentialsRepository.findByClientCode(clientCode)
                .orElseThrow(() -> new RuntimeException("Client not found"));
            
            existing.setUserId(updatedCredentials.getUserId());
            existing.setPassword(updatedCredentials.getPassword());
            existing.setApiKey(updatedCredentials.getApiKey());
            existing.setTotpSecret(updatedCredentials.getTotpSecret());
            existing.setTwoFa(updatedCredentials.getTwoFa());
            existing.setActive(updatedCredentials.isActive());
            existing.setMaster(updatedCredentials.isMaster());
            existing.setUpdatedAt(java.time.LocalDateTime.now());
            
            ClientCredentials saved = credentialsRepository.save(existing);
            response.put("status", "SUCCESS");
            response.put("message", "Client updated successfully");
            response.put("data", formatClientResponse(saved));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PatchMapping("/update-field/{clientCode}")
    public ResponseEntity<Map<String, Object>> updateClientField(
            @PathVariable String clientCode,
            @RequestBody Map<String, Object> updates) {
        Map<String, Object> response = new HashMap<>();
        try {
            ClientCredentials existing = credentialsRepository.findByClientCode(clientCode)
                .orElseThrow(() -> new RuntimeException("Client not found"));
            
            if (updates.containsKey("user_id")) {
                existing.setUserId((String) updates.get("user_id"));
            }
            if (updates.containsKey("password")) {
                existing.setPassword((String) updates.get("password"));
            }
            if (updates.containsKey("api_key")) {
                existing.setApiKey((String) updates.get("api_key"));
            }
            if (updates.containsKey("totp_secret")) {
                existing.setTotpSecret((String) updates.get("totp_secret"));
            }
            if (updates.containsKey("two_fa")) {
                existing.setTwoFa((String) updates.get("two_fa"));
            }
            if (updates.containsKey("is_active")) {
                existing.setActive((Boolean) updates.get("is_active"));
            }
            if (updates.containsKey("is_master")) {
                existing.setMaster((Boolean) updates.get("is_master"));
            }
            
            existing.setUpdatedAt(java.time.LocalDateTime.now());
            
            if (updates.containsKey("password") || updates.containsKey("api_key") || 
                updates.containsKey("totp_secret")) {
                existing.setAuthorization(null);
                existing.setTokenExpiry(null);
            }
            
            ClientCredentials saved = credentialsRepository.save(existing);
            response.put("status", "SUCCESS");
            response.put("message", "Client fields updated successfully");
            response.put("updated_fields", updates.keySet());
            response.put("data", formatClientResponse(saved));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping("/delete/{clientCode}")
    public ResponseEntity<Map<String, String>> deleteClient(@PathVariable String clientCode) {
        Map<String, String> response = new HashMap<>();
        try {
            ClientCredentials client = credentialsRepository.findByClientCode(clientCode)
                .orElseThrow(() -> new RuntimeException("Client not found"));
            credentialsRepository.delete(client);
            response.put("status", "SUCCESS");
            response.put("message", "Client deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    private Map<String, Object> formatClientResponse(ClientCredentials client) {
        Map<String, Object> data = new HashMap<>();
        data.put("client_code", client.getClientCode());
        data.put("user_id", client.getUserId());
        data.put("password", client.getPassword());
        data.put("api_key", client.getApiKey());
        data.put("totp_secret", client.getTotpSecret());
        data.put("two_fa", client.getTwoFa());
        data.put("is_active", client.isActive());
        data.put("is_master", client.isMaster());
        
        // Add current TOTP if secret exists
        if (client.getTotpSecret() != null && !client.getTotpSecret().isEmpty()) {
            try {
                String currentTotp = totpService.generateTotp(client.getTotpSecret());
                int remainingSeconds = totpService.getRemainingSeconds();
                
                Map<String, Object> totpInfo = new HashMap<>();
                totpInfo.put("current_totp", currentTotp);
                totpInfo.put("expires_in_seconds", remainingSeconds);
                data.put("totp_info", totpInfo);
            } catch (Exception e) {
                // Ignore TOTP generation errors in response formatting
            }
        }
        
        // Add authentication status
        data.put("is_authenticated", client.getAuthorization() != null && 
            client.getTokenExpiry() != null && 
            client.getTokenExpiry().isAfter(java.time.LocalDateTime.now()));
        
        // Format dates
        if (client.getLastLogin() != null) {
            Map<String, String> lastLogin = new HashMap<>();
            lastLogin.put("$date", client.getLastLogin().toString() + "Z");
            data.put("last_login", lastLogin);
        }
        
        if (client.getTokenExpiry() != null) {
            Map<String, String> tokenExpiry = new HashMap<>();
            tokenExpiry.put("$date", client.getTokenExpiry().toString() + "Z");
            data.put("token_expiry", tokenExpiry);
        }
        
        if (client.getCreatedAt() != null) {
            Map<String, String> createdAt = new HashMap<>();
            createdAt.put("$date", client.getCreatedAt().toString() + "Z");
            data.put("created_at", createdAt);
        }
        
        if (client.getUpdatedAt() != null) {
            Map<String, String> updatedAt = new HashMap<>();
            updatedAt.put("$date", client.getUpdatedAt().toString() + "Z");
            data.put("updated_at", updatedAt);
        }
        
        return data;
    }
}

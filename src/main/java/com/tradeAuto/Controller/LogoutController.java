package com.tradeAuto.Controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tradeAuto.service.LogoutService;

@RestController
@RequestMapping("/api/client")
@CrossOrigin(origins = "http://localhost:3000")
public class LogoutController {

    @Autowired
    private LogoutService logoutService;


    @DeleteMapping("/logout/{clientCode}")
    public ResponseEntity<Map<String, Object>> logoutClient(@PathVariable String clientCode) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = logoutService.logoutClient(clientCode.toUpperCase());
            
            response.put("status", success ? "SUCCESS" : "PARTIAL_SUCCESS");
            response.put("message", success 
                ? "Client logged out successfully" 
                : "Local token cleared but API logout failed");
            response.put("clientCode", clientCode.toUpperCase());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/logout-all")
    public ResponseEntity<Map<String, Object>> logoutAllClients() {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Boolean> results = logoutService.logoutAllClients();
            
            long successCount = results.values().stream()
                .filter(Boolean::booleanValue).count();
            
            response.put("status", "SUCCESS");
            response.put("message", String.format("Logged out %d/%d clients", 
                successCount, results.size()));
            response.put("results", results);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/auth-status/{clientCode}")
    public ResponseEntity<Map<String, Object>> checkAuthStatus(@PathVariable String clientCode) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean isAuthenticated = logoutService.isClientAuthenticated(clientCode.toUpperCase());
            
            response.put("clientCode", clientCode.toUpperCase());
            response.put("isAuthenticated", isAuthenticated);
            response.put("status", isAuthenticated ? "AUTHENTICATED" : "NOT_AUTHENTICATED");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/status-all")
    public ResponseEntity<Map<String, Object>> getAllClientsStatus() {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Map<String, Object>> statusMap = logoutService.getAllClientsStatus();
            
            long authenticatedCount = statusMap.values().stream()
                .filter(status -> (Boolean) status.get("isAuthenticated"))
                .count();
            
            response.put("status", "SUCCESS");
            response.put("totalClients", statusMap.size());
            response.put("authenticatedClients", authenticatedCount);
            response.put("clients", statusMap);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }


    @PostMapping("/reauth/{clientCode}")
    public ResponseEntity<Map<String, Object>> reauthenticateClient(@PathVariable String clientCode) {
        Map<String, Object> response = new HashMap<>();
        try {
            // First logout
            logoutService.logoutClient(clientCode.toUpperCase());
            
            response.put("status", "SUCCESS");
            response.put("message", "Client logged out. Call /api/client/authenticate/" + clientCode + " to re-authenticate");
            response.put("clientCode", clientCode.toUpperCase());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
package com.tradeAuto.Controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tradeAuto.model.CancelOrderRequest;
import com.tradeAuto.model.CancelOrderResponse;
import com.tradeAuto.model.OrderRequest;
import com.tradeAuto.model.OrderResponse;
import com.tradeAuto.service.MotilalOswalApiClient;
import com.tradeAuto.service.TradeReplicationService;

@RestController
@RequestMapping("/api/trade")
@CrossOrigin(origins = "http://localhost:3000")
public class TradeReplicationController {

    @Autowired
    private TradeReplicationService tradeReplicationService;
    
    @Autowired
    private MotilalOswalApiClient motilalOswalApiClient;

    @PostMapping("/place-order")
    public ResponseEntity<Map<String, Object>> placeOrder(@RequestBody OrderRequest orderRequest) {
        try {
            Map<String, OrderResponse> results = tradeReplicationService.placeOrderWithReplication(orderRequest);
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "SUCCESS");
            response.put("message", "Orders placed successfully for all clients");
            response.put("results", results);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "ERROR");
            errorResponse.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @PostMapping("/cancel-order")
    public ResponseEntity<Map<String, Object>> cancelOrder(@RequestBody CancelOrderRequest cancelRequest) {
        try {
            CancelOrderResponse result = motilalOswalApiClient.cancelOrder(cancelRequest);
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", result.getStatus());
            response.put("message", result.getMessage());
            response.put("errorcode", result.getErrorcode());
            response.put("clientcode", result.getClientcode());
            response.put("uniqueorderid", result.getUniqueorderid());
            
            if ("SUCCESS".equalsIgnoreCase(result.getStatus())) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "ERROR");
            errorResponse.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }


    @PostMapping("/cancel-order-all")
    public ResponseEntity<Map<String, Object>> cancelOrderAll(@RequestBody Map<String, String> request) {
        try {
            String uniqueOrderId = request.get("uniqueorderid");
            
            if (uniqueOrderId == null || uniqueOrderId.isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("status", "ERROR");
                errorResponse.put("message", "uniqueorderid is required");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            // Master client
            String masterClient = "SOAR1661";
            // Replica clients
            String[] replicaClients = {"SOAR1210", "SOAR1439"};
            Map<String, CancelOrderResponse> results = new HashMap<>();
            // Cancel master order
            CancelOrderRequest masterRequest = new CancelOrderRequest(masterClient, uniqueOrderId);
            results.put(masterClient, motilalOswalApiClient.cancelOrder(masterRequest));
            // Cancel replica orders
            for (String client : replicaClients) {
                CancelOrderRequest replicaRequest = new CancelOrderRequest(client, uniqueOrderId);
                results.put(client, motilalOswalApiClient.cancelOrder(replicaRequest));
                // Small delay between requests
                Thread.sleep(500);
            }
            Map<String, Object> response = new HashMap<>();
            response.put("status", "SUCCESS");
            response.put("message", "Cancel orders sent for all clients");
            response.put("results", results);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "ERROR");
            errorResponse.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "Trade Replication Service is running");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> getConfiguration() {
        Map<String, Object> response = new HashMap<>();
        response.put("master_client", "soar1661");
        response.put("replicate_to_clients", new String[]{"soar1210", "soar1439"});
        response.put("description", "When soar1661 places an order, it will automatically replicate to soar1210 and soar1439");
        return ResponseEntity.ok(response);
    }
}

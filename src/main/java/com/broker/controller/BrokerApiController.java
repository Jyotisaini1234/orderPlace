package com.broker.controller;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.broker.model.OrderRequest;
import com.broker.model.OrderResponse;
import com.broker.model.CancelOrderRequest;
import com.broker.model.CancelOrderResponse;
import com.broker.service.MotilalOswalApiClient;

@RestController
@RequestMapping("/api/broker")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8081"})
public class BrokerApiController {

    @Autowired
    private MotilalOswalApiClient apiClient;

    @PostMapping("/place-order")
    public ResponseEntity<OrderResponse> placeOrder(@RequestBody OrderRequest orderRequest) {
        OrderResponse response = apiClient.placeOrder(orderRequest);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/cancel-order")
    public ResponseEntity<CancelOrderResponse> cancelOrder(@RequestBody CancelOrderRequest cancelRequest) {
        CancelOrderResponse response = apiClient.cancelOrder(cancelRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "Broker Service"
        ));
    }
}
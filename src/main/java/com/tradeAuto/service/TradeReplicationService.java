package com.tradeAuto.service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tradeAuto.model.ClientCredentials;
import com.tradeAuto.model.OrderRequest;
import com.tradeAuto.model.OrderResponse;
import com.tradeAuto.model.TradeLog;
import com.tradeAuto.repository.ClientCredentialsRepository;
import com.tradeAuto.repository.TradeLogRepository;

@Service
public class TradeReplicationService {

    private static final Logger logger = LoggerFactory.getLogger(TradeReplicationService.class);

    @Autowired
    private MotilalOswalApiClient apiClient;

    @Autowired
    private TradeLogRepository tradeLogRepository;

    @Autowired
    private ClientCredentialsRepository credentialsRepository;

    public Map<String, OrderResponse> placeOrderWithReplication(OrderRequest orderRequest) {
        Map<String, OrderResponse> results = new HashMap<>();
        String originalClient = orderRequest.getClientcode().toUpperCase().trim();

        // Verify master client
        ClientCredentials masterCreds = credentialsRepository.findByClientCode(originalClient)
            .orElseThrow(() -> new IllegalArgumentException("Client not found: " + originalClient));

        if (!masterCreds.isMaster()) {
            throw new IllegalArgumentException("Orders can only be placed from master client");
        }

        logger.info("=== PLACING ORDER WITH REPLICATION ===");
        logger.info("Master Client: {}", originalClient);

        // Place master order
        try {
            logger.info(">>> Placing order for MASTER client: {}", originalClient);
            OrderResponse masterResponse = apiClient.placeOrder(orderRequest);
            results.put(originalClient, masterResponse);
            logTrade(originalClient, originalClient, orderRequest, masterResponse);
            
            if ("SUCCESS".equalsIgnoreCase(masterResponse.getStatus())) {
                logger.info("✓ MASTER ORDER SUCCESS - UniqueOrderId: {}", 
                    masterResponse.getUniqueorderid());
            } else {
                logger.error("✗ MASTER ORDER FAILED - Status: {}", 
                    masterResponse.getStatus());
            }
        } catch (Exception e) {
            logger.error("Failed to place master order", e);
            OrderResponse errorResponse = createErrorResponse(originalClient, e.getMessage());
            results.put(originalClient, errorResponse);
            logTrade(originalClient, originalClient, orderRequest, errorResponse);
        }

        // Replicate to followers
        List<ClientCredentials> followers = credentialsRepository.findAllActiveFollowers();
        logger.info(">>> Replicating to {} follower clients", followers.size());

        for (ClientCredentials follower : followers) {
            try {
                logger.info(">>> Placing order for FOLLOWER: {}", follower.getClientCode());
                
                OrderRequest followerOrder = orderRequest.clone();
                followerOrder.setClientcode(follower.getClientCode());
                
                OrderResponse followerResponse = apiClient.placeOrder(followerOrder);
                results.put(follower.getClientCode(), followerResponse);
                logTrade(originalClient, follower.getClientCode(), followerOrder, followerResponse);
                
                if ("SUCCESS".equalsIgnoreCase(followerResponse.getStatus())) {
                    logger.info("✓ FOLLOWER ORDER SUCCESS - Client: {}", 
                        follower.getClientCode());
                } else {
                    logger.error("✗ FOLLOWER ORDER FAILED - Client: {}", 
                        follower.getClientCode());
                }
                
                Thread.sleep(500);
                
            } catch (Exception e) {
                logger.error("Failed to place follower order: {}", follower.getClientCode(), e);
                OrderResponse errorResponse = createErrorResponse(follower.getClientCode(), e.getMessage());
                results.put(follower.getClientCode(), errorResponse);
                logTrade(originalClient, follower.getClientCode(), orderRequest, errorResponse);
            }
        }

        logger.info("=== ORDER PLACEMENT COMPLETED ===");
        long successCount = results.values().stream()
            .filter(r -> "SUCCESS".equalsIgnoreCase(r.getStatus())).count();
        logger.info("Successful orders: {}/{}", successCount, results.size());

        return results;
    }

    private void logTrade(String masterClient, String replicatedClient, OrderRequest orderRequest, OrderResponse response) {
        try {
            TradeLog tradeLog = new TradeLog();
            tradeLog.setMasterClient(masterClient);
            tradeLog.setReplicatedClient(replicatedClient);
            tradeLog.setExchange(orderRequest.getExchange());
            tradeLog.setSymbolToken(orderRequest.getSymboltoken());
            tradeLog.setBuyOrSell(orderRequest.getBuyorsell());
            tradeLog.setOrderType(orderRequest.getOrdertype());
            tradeLog.setQuantity(orderRequest.getQuantityinlot());
            tradeLog.setPrice(orderRequest.getPrice());
            tradeLog.setUniqueOrderId(response.getUniqueorderid());
            tradeLog.setStatus(response.getStatus());
            tradeLog.setMessage(response.getMessage());
            tradeLog.setErrorCode(response.getErrorcode());
            tradeLogRepository.save(tradeLog);
        } catch (Exception e) {
            logger.error("Failed to log trade", e);
        }
    }

    private OrderResponse createErrorResponse(String clientCode, String message) {
        OrderResponse errorResponse = new OrderResponse();
        errorResponse.setStatus("ERROR");
        errorResponse.setMessage("Order placement failed: " + message);
        errorResponse.setErrorcode("PLACEMENT_ERROR");
        errorResponse.setClientcode(clientCode);
        return errorResponse;
    }
}

package com.tradeAuto.service;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tradeAuto.model.CancelOrderRequest;
import com.tradeAuto.model.CancelOrderResponse;
import com.tradeAuto.model.ClientCredentials;
import com.tradeAuto.model.OrderRequest;
import com.tradeAuto.model.OrderResponse;
import com.tradeAuto.repository.ClientCredentialsRepository;

@Component
public class MotilalOswalApiClient {

    private static final Logger logger = LoggerFactory.getLogger(MotilalOswalApiClient.class);

    @Value("${motilal.api.base-url}")
    private String baseUrl;

    @Value("${motilal.api.client-local-ip}")
    private String clientLocalIp;

    @Value("${motilal.api.client-public-ip}")
    private String clientPublicIp;

    @Value("${motilal.api.mac-address}")
    private String macAddress;

    @Value("${motilal.api.source-id}")
    private String sourceId;

    @Autowired
    private ClientCredentialsRepository credentialsRepository;

    @Autowired
    private MotilalAuthenticationService authService;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public MotilalOswalApiClient() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    public OrderResponse placeOrder(OrderRequest orderRequest) {
        try {
            String clientCode = orderRequest.getClientcode().toUpperCase().trim();
            
            // Get credentials from DB
            ClientCredentials credentials = credentialsRepository.findByClientCode(clientCode)
                .orElseThrow(() -> new RuntimeException("Client not found: " + clientCode));

            // Authenticate if needed
            if (credentials.getTokenExpiry() == null || 
                credentials.getTokenExpiry().isBefore(java.time.LocalDateTime.now())) {
                logger.info("Token expired, re-authenticating client: {}", clientCode);
                boolean authSuccess = authService.authenticateClient(clientCode);
                if (!authSuccess) {
                    return createErrorResponse(clientCode, "Authentication failed", "AUTH_ERROR");
                }
                // Reload credentials to get updated token
                credentials = credentialsRepository.findByClientCode(clientCode).get();
            }

            String url = baseUrl + "/rest/trans/v1/placeorder";
            HttpHeaders headers = createHeaders(credentials);
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("clientcode", clientCode);
            requestBody.put("exchange", orderRequest.getExchange());
            requestBody.put("symboltoken", orderRequest.getSymboltoken());
            requestBody.put("buyorsell", orderRequest.getBuyorsell());
            requestBody.put("ordertype", orderRequest.getOrdertype());
            requestBody.put("producttype", orderRequest.getProducttype());
            requestBody.put("orderduration", orderRequest.getOrderduration());
            requestBody.put("price", orderRequest.getPrice());
            requestBody.put("triggerprice", orderRequest.getTriggerprice());
            requestBody.put("quantityinlot", orderRequest.getQuantityinlot());
            requestBody.put("disclosedquantity", orderRequest.getDisclosedquantity());
            requestBody.put("amoorder", orderRequest.getAmoorder());
            requestBody.put("goodtilldate", orderRequest.getGoodtilldate() != null ? orderRequest.getGoodtilldate() : "");
            
            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);
            
            logger.info("Placing order - Client: {}, Symbol: {}, Type: {}", 
                clientCode, orderRequest.getSymboltoken(), orderRequest.getBuyorsell());
            
            ResponseEntity<OrderResponse> responseEntity = restTemplate.exchange(
                url, HttpMethod.POST, requestEntity, OrderResponse.class);
            
            OrderResponse response = responseEntity.getBody();
            if (response != null) {
                response.setClientcode(clientCode);
                logger.info("Order response - Client: {}, Status: {}", 
                    clientCode, response.getStatus());
            }
            
            return response;
            
        } catch (Exception e) {
            logger.error("Error placing order", e);
            return createErrorResponse(
                orderRequest.getClientcode().toUpperCase(), 
                "Order placement failed: " + e.getMessage(), 
                "API_ERROR");
        }
    }

    private HttpHeaders createHeaders(ClientCredentials credentials) {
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
        return headers;
    }

    private OrderResponse createErrorResponse(String clientCode, String message, String errorCode) {
        OrderResponse errorResponse = new OrderResponse();
        errorResponse.setStatus("ERROR");
        errorResponse.setMessage(message);
        errorResponse.setErrorcode(errorCode);
        errorResponse.setClientcode(clientCode);
        return errorResponse;
    }

        public CancelOrderResponse cancelOrder(CancelOrderRequest cancelRequest) {
        try {
            String clientCode = cancelRequest.getClientcode().toUpperCase().trim();
            
            // Get credentials from DB
            ClientCredentials credentials = credentialsRepository.findByClientCode(clientCode)
                .orElseThrow(() -> new RuntimeException("Client not found: " + clientCode));

            // Authenticate if needed
            if (credentials.getTokenExpiry() == null || 
                credentials.getTokenExpiry().isBefore(java.time.LocalDateTime.now())) {
                logger.info("Token expired, re-authenticating client: {}", clientCode);
                boolean authSuccess = authService.authenticateClient(clientCode);
                if (!authSuccess) {
                    return createCancelErrorResponse(clientCode, 
                        cancelRequest.getUniqueorderid(), 
                        "Authentication failed", 
                        "AUTH_ERROR");
                }
                // Reload credentials to get updated token
                credentials = credentialsRepository.findByClientCode(clientCode).get();
            }

            String url = baseUrl + "/rest/trans/v1/cancelorder";
            HttpHeaders headers = createHeaders(credentials);
            
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("clientcode", clientCode);
            requestBody.put("uniqueorderid", cancelRequest.getUniqueorderid());
            
            HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(requestBody, headers);
            
            logger.info("Cancelling order - Client: {}, OrderID: {}", 
                clientCode, cancelRequest.getUniqueorderid());
            
            ResponseEntity<CancelOrderResponse> responseEntity = restTemplate.exchange(
                url, HttpMethod.POST, requestEntity, CancelOrderResponse.class);
            
            CancelOrderResponse response = responseEntity.getBody();
            if (response != null) {
                response.setClientcode(clientCode);
                response.setUniqueorderid(cancelRequest.getUniqueorderid());
                logger.info("Cancel order response - Client: {}, Status: {}", 
                    clientCode, response.getStatus());
            }
            
            return response;
            
        } catch (Exception e) {
            logger.error("Error cancelling order", e);
            return createCancelErrorResponse(
                cancelRequest.getClientcode().toUpperCase(), 
                cancelRequest.getUniqueorderid(),
                "Order cancellation failed: " + e.getMessage(), 
                "API_ERROR");
        }
    }

    private CancelOrderResponse createCancelErrorResponse(String clientCode, 
                                                          String orderId, 
                                                          String message, 
                                                          String errorCode) {
        CancelOrderResponse errorResponse = new CancelOrderResponse();
        errorResponse.setStatus("ERROR");
        errorResponse.setMessage(message);
        errorResponse.setErrorcode(errorCode);
        errorResponse.setClientcode(clientCode);
        errorResponse.setUniqueorderid(orderId);
        return errorResponse;
    }

}

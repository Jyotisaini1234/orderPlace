package com.tradeAuto.service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tradeAuto.model.ClientCredentials;
import com.tradeAuto.repository.ClientCredentialsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class MotilalAuthenticationService {

    private static final Logger logger = LoggerFactory.getLogger(MotilalAuthenticationService.class);

    @Autowired
    private ClientCredentialsRepository credentialsRepository;

    @Autowired
    private TotpService totpService;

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

    @Value("${motilal.api.os-name:Windows}")
    private String osName;

    @Value("${motilal.api.os-version:10}")
    private String osVersion;

    @Value("${motilal.api.device-model:AHV}")
    private String deviceModel;

    @Value("${motilal.api.manufacturer:DELL}")
    private String manufacturer;

    @Value("${motilal.api.product-name:TradeReplication}")
    private String productName;

    @Value("${motilal.api.product-version:1}")
    private String productVersion;

    @Value("${motilal.api.browser-name:Chrome}")
    private String browserName;

    @Value("${motilal.api.browser-version:126.0}")
    private String browserVersion;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public MotilalAuthenticationService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    public boolean authenticateClient(String clientCode) {
        try {
            ClientCredentials credentials = credentialsRepository.findByClientCode(clientCode)
                .orElseThrow(() -> new RuntimeException("Client not found: " + clientCode));

            if (!credentials.isActive()) {
                logger.error("Client is not active: {}", clientCode);
                return false;
            }

            // Check token validity (8 hours)
            if (credentials.getTokenExpiry() != null && 
                credentials.getTokenExpiry().isAfter(LocalDateTime.now())) {
                logger.info("✓ Using existing valid token for client: {}", clientCode);
                
                // Show current TOTP even when token is valid
                if (credentials.getTotpSecret() != null && !credentials.getTotpSecret().isEmpty()) {
                    logger.info("Current TOTP Info for client: {}", clientCode);
                    totpService.debugTotpWindow(credentials.getTotpSecret());
                    String currentTotp = totpService.generateTotp(credentials.getTotpSecret());
                    logger.info("Current TOTP: {} (Expires in {} seconds)", 
                        currentTotp, totpService.getRemainingSeconds());
                }
                
                return true;
            }

            logger.info("→ Token expired or missing, performing fresh authentication for: {}", clientCode);

            if (credentials.getTotpSecret() != null && !credentials.getTotpSecret().isEmpty()) {
                logger.info("Generating TOTP for client: {}", clientCode);
                totpService.debugTotpWindow(credentials.getTotpSecret());
                String newTotp = totpService.generateTotp(credentials.getTotpSecret());
                credentials.setTotpToken(newTotp);
                logger.info("Using TOTP: {} (Expires in {} seconds)", 
                    newTotp, totpService.getRemainingSeconds());
            }

            boolean loginSuccess = performLogin(credentials);

            if (loginSuccess) {
                // Reload to ensure we have the latest data
                credentials = credentialsRepository.findByClientCode(clientCode)
                    .orElseThrow(() -> new RuntimeException("Client not found after login"));
                
                credentials.setLastLogin(LocalDateTime.now());
                credentials.setTokenExpiry(LocalDateTime.now().plusHours(8));
                credentials.setUpdatedAt(LocalDateTime.now());
                credentialsRepository.save(credentials);
                
                logger.info("✓ Successfully authenticated client: {} - Token valid until: {}", 
                    clientCode, credentials.getTokenExpiry());
                return true;
            }
            
            logger.error("✗ Authentication failed for client: {}", clientCode);
            return false;

        } catch (Exception e) {
            logger.error("✗ Authentication error for client: {}", clientCode, e);
            return false;
        }
    }

    private boolean performLogin(ClientCredentials credentials) {
        try {
            String url = baseUrl + "/rest/login/v3/authdirectapi";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Accept", "application/json");
            headers.set("User-Agent", "MOSL/V.1.1.0");
            headers.set("Authorization", credentials.getAuthorization());
            headers.set("apikey", credentials.getApiKey());
            headers.set("macaddress", macAddress);
            headers.set("clientlocalip", clientLocalIp);
            headers.set("sourceid", sourceId);
            headers.set("clientpublicip", clientPublicIp);
            headers.set("vendorinfo", credentials.getClientCode());
            headers.set("osname", osName);
            headers.set("osversion", osVersion);
            headers.set("devicemodel", deviceModel);
            headers.set("manufacturer", manufacturer);
            headers.set("productname", productName);
            headers.set("productversion", productVersion);
            headers.set("browsername", browserName);
            headers.set("browserversion", browserVersion);
            String combinedPassword = credentials.getPassword() + credentials.getApiKey();
            String encryptedPassword = encryptPassword(combinedPassword);
            logger.debug("Password combination: password + apiKey");
            logger.debug("Encrypted password length: {}", encryptedPassword.length());
            Map<String, String> loginRequest = new HashMap<>();
            loginRequest.put("userid", credentials.getUserId().toUpperCase());
            loginRequest.put("password", encryptedPassword);
            loginRequest.put("2FA", credentials.getTwoFa());
            if (credentials.getTotpToken() != null && !credentials.getTotpToken().isEmpty()) {
                loginRequest.put("totp", credentials.getTotpToken());
                logger.info("Sending TOTP in request: {}", credentials.getTotpToken());
            }
            HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(loginRequest, headers);
            logger.info("→ Attempting login for client: {}", credentials.getClientCode());
            logger.debug("URL: {}", url);
            logger.debug("Body: {}", objectMapper.writeValueAsString(loginRequest));
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);
            String responseBody = response.getBody();
            logger.debug("Response Status: {}", response.getStatusCode());
            logger.debug("Response Body: {}", responseBody);
            if (response.getStatusCode() == HttpStatus.OK && responseBody != null) {
                try {
                    JsonNode jsonResponse = objectMapper.readTree(responseBody);
                    String status = jsonResponse.path("status").asText();
                    logger.info("API Response Status: {}", status);
                    if ("SUCCESS".equalsIgnoreCase(status)) {
                        String authToken = jsonResponse.path("AuthToken").asText();
                        if (authToken != null && !authToken.isEmpty()) {
                            credentials.setAuthorization(authToken);
                            credentials.setTokenExpiry(LocalDateTime.now().plusHours(8));
                            credentials.setLastLogin(LocalDateTime.now());
                            credentials.setUpdatedAt(LocalDateTime.now());
                            credentialsRepository.save(credentials);
                            logger.info("✓ AuthToken received and saved: {}...", 
                                authToken.substring(0, Math.min(20, authToken.length())));
                            logger.info("✓ Token valid until: {}", credentials.getTokenExpiry());
                            return true;
                        } else {
                            logger.warn("⚠ SUCCESS but no AuthToken in response");
                            return false;
                        }
                    } else {
                        String message = jsonResponse.path("message").asText();
                        String errorCode = jsonResponse.path("errorcode").asText();
                        logger.error("✗ Login failed - Status: {}, Message: {}, ErrorCode: {}", 
                            status, message, errorCode);
                        return false;
                    }
                } catch (Exception jsonEx) {
                    logger.error("✗ Failed to parse JSON response", jsonEx);
                    logger.error("Raw response: {}", responseBody);
                    return false;
                }
            }
            logger.error("✗ Unexpected HTTP status: {}", response.getStatusCode());
            return false;
        } catch (Exception e) {
            logger.error("✗ Login API call exception for client: {}", 
                credentials.getClientCode(), e);
            return false;
        }
    }

    private String encryptPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            logger.error("Error encrypting password", e);
            throw new RuntimeException("Password encryption failed", e);
        }
    }

    public void authenticateAllClients() {
        logger.info("====== AUTHENTICATING ALL CLIENTS ======");
        var allClients = credentialsRepository.findAllActiveClients();
        logger.info("Found {} active clients to authenticate", allClients.size());
        int successCount = 0;
        int failureCount = 0;
        
        for (ClientCredentials client : allClients) {
            try {
                logger.info("\n--- Authenticating: {} ---", client.getClientCode());
                boolean success = authenticateClient(client.getClientCode());
                
                if (success) {
                    successCount++;
                } else {
                    failureCount++;
                }
                Thread.sleep(2000);
                
            } catch (Exception e) {
                failureCount++;
                logger.error("✗ Failed to authenticate: {}", client.getClientCode(), e);
            }
        }
        logger.info("\n====== AUTHENTICATION SUMMARY ======");
        logger.info("Total: {}", allClients.size());
        logger.info("✓ Success: {}", successCount);
        logger.info("✗ Failed: {}", failureCount);
        logger.info("====================================\n");
    }
}
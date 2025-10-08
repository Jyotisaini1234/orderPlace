package com.tradeAuto.service;
import java.nio.ByteBuffer;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Base32;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class TotpService {
    
    private static final Logger logger = LoggerFactory.getLogger(TotpService.class);
    private static final int TIME_STEP = 30;
    private static final int DIGITS = 6;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    public String generateTotp(String base32Secret) {
        try {
            logger.debug("=== TOTP Generation Started ===");
            
            Base32 base32 = new Base32();
            byte[] keyBytes = base32.decode(base32Secret);
            
            long currentEpochSeconds = Instant.now().getEpochSecond();
            long timeCounter = currentEpochSeconds / TIME_STEP;
            
            String currentTime = Instant.now()
                .atZone(ZoneId.systemDefault())
                .format(TIME_FORMATTER);
            
            logger.info("🔐 TOTP Secret (first 8 chars): {}...",  base32Secret.substring(0, Math.min(8, base32Secret.length())));
            logger.info("⏰ Current Time: {}", currentTime);
            logger.info("⏱️  Epoch Seconds: {}", currentEpochSeconds);
            logger.info("🔢 Time Counter: {} (Epoch / {})", timeCounter, TIME_STEP);
            String totp = generateTotpForTime(keyBytes, timeCounter);
            logger.info("✅ Generated TOTP: {}", totp);
            logger.debug("=== TOTP Generation Completed ===");
            return totp;
        } catch (Exception e) {
            logger.error("❌ Error generating TOTP: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to generate TOTP", e);
        }
    }

    private String generateTotpForTime(byte[] key, long counter) throws Exception {
        byte[] data = ByteBuffer.allocate(8).putLong(counter).array();
        
        Mac mac = Mac.getInstance("HmacSHA1");
        mac.init(new SecretKeySpec(key, "HmacSHA1"));
        byte[] hash = mac.doFinal(data);
        
        int offset = hash[hash.length - 1] & 0xf;
        int binary = ((hash[offset] & 0x7f) << 24)
                   | ((hash[offset + 1] & 0xff) << 16)
                   | ((hash[offset + 2] & 0xff) << 8)
                   | (hash[offset + 3] & 0xff);
        
        int otp = binary % (int) Math.pow(10, DIGITS);
        
        logger.debug("🔐 HMAC Offset: {}, Binary: {}, OTP: {}", offset, binary, otp);
        
        return String.format("%0" + DIGITS + "d", otp);
    }

    public boolean verifyTotp(String base32Secret, String providedTotp) {
        try {
            logger.info("🔍 Verifying TOTP...");
            logger.info("📥 Provided TOTP: {}", providedTotp);
            
            String generatedTotp = generateTotp(base32Secret);
            boolean isValid = generatedTotp.equals(providedTotp);
            
            if (isValid) {
                logger.info("✅ TOTP Verification: SUCCESS");
            } else {
                logger.warn("❌ TOTP Verification: FAILED");
                logger.warn("Expected: {}, Got: {}", generatedTotp, providedTotp);
            }
            
            return isValid;
        } catch (Exception e) {
            logger.error("❌ Error verifying TOTP: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Get remaining seconds until TOTP expires
     */
    public int getRemainingSeconds() {
        long currentEpochSeconds = Instant.now().getEpochSecond();
        int remainingSeconds = TIME_STEP - (int)(currentEpochSeconds % TIME_STEP);
        logger.debug("⏳ TOTP expires in {} seconds", remainingSeconds);
        return remainingSeconds;
    }
    
 
    public void debugTotpWindow(String base32Secret) {
        try {
            logger.info("=== TOTP Debug Window ===");
            
            Base32 base32 = new Base32();
            byte[] keyBytes = base32.decode(base32Secret);
            
            long currentEpochSeconds = Instant.now().getEpochSecond();
            long currentCounter = currentEpochSeconds / TIME_STEP;
            
            String previousTotp = generateTotpForTime(keyBytes, currentCounter - 1);
            String currentTotp = generateTotpForTime(keyBytes, currentCounter);
            String nextTotp = generateTotpForTime(keyBytes, currentCounter + 1);
            
            logger.info("🕐 Previous TOTP (-30s): {}", previousTotp);
            logger.info("🕑 Current TOTP:         {}", currentTotp);
            logger.info("🕒 Next TOTP (+30s):     {}", nextTotp);
            logger.info("⏳ Expires in: {} seconds", getRemainingSeconds());
            logger.info("========================");
            
        } catch (Exception e) {
            logger.error("Error in TOTP debug window: {}", e.getMessage(), e);
        }
    }
}
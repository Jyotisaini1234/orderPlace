package com.tradeAuto.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@EnableScheduling
public class AuthenticationScheduler {

    private static final Logger logger = LoggerFactory.getLogger(AuthenticationScheduler.class);

    @Autowired
    private MotilalAuthenticationService authService;

    @Value("${trade.auto-auth.enabled:false}")
    private boolean autoAuthEnabled;

    @Scheduled(cron = "${trade.auto-auth.cron:0 0 */6 * * *}")
    public void scheduleAuthentication() {
        if (!autoAuthEnabled) {
            logger.debug("Auto-authentication is disabled");
            return;
        }

        logger.info("====== SCHEDULED AUTHENTICATION STARTED ======");
        try {
            authService.authenticateAllClients();
            logger.info("====== SCHEDULED AUTHENTICATION COMPLETED ======");
        } catch (Exception e) {
            logger.error("Scheduled authentication failed", e);
        }
    }

    @Scheduled(initialDelay = 10000, fixedDelay = Long.MAX_VALUE)
    public void authenticateOnStartup() {
        if (!autoAuthEnabled) {
            return;
        }

        logger.info("====== STARTUP AUTHENTICATION ======");
        try {
            authService.authenticateAllClients();
            logger.info("====== STARTUP AUTHENTICATION COMPLETED ======");
        } catch (Exception e) {
            logger.error("Startup authentication failed", e);
        }
    }
}

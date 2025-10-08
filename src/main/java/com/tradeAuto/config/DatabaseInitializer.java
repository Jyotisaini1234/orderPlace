package com.tradeAuto.config;

import com.tradeAuto.model.ClientCredentials;
import com.tradeAuto.repository.ClientCredentialsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;


@Component
public class DatabaseInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseInitializer.class);

    @Autowired
    private ClientCredentialsRepository credentialsRepository;

    @Override
    public void run(String... args) throws Exception {
        logger.info("Checking if initial data needs to be loaded...");

        // Agar database already populated hai to skip karo
        if (credentialsRepository.count() > 0) {
            logger.info("Database already contains {} clients. Skipping initialization.", 
                credentialsRepository.count());
            return;
        }

        logger.info("Initializing database with sample client data...");

        // Master Client - SOAR1661
        ClientCredentials master = new ClientCredentials();
        master.setClientCode("SOAR1661");
        master.setUserId("soar1661");
        master.setPassword("Jyoti#9871");
        master.setApiKey("lCQC43vBYDqQgefy");
        master.setAuthorization("58dea4c59c484aa695fb8905e4c12190_M");
        master.setTwoFa("CTLPJ9926L");
        master.setTotpSecret(""); // Add TOTP secret if available
        master.setMaster(true);
        master.setActive(true);
        credentialsRepository.save(master);
        logger.info("✓ Master client created: SOAR1661");

        // Follower Client 1 - SOAR1210
        ClientCredentials follower1 = new ClientCredentials();
        follower1.setClientCode("SOAR1210");
        follower1.setUserId("soar1210");
        follower1.setPassword("Soar#1210");
        follower1.setApiKey("fEFNmRugttmNxU9j");
        follower1.setAuthorization("24e50ae7fde04822a33e6e74f3b89c18_M");
        follower1.setTwoFa("AKBPA8272D");
        follower1.setTotpSecret(""); // Add TOTP secret if available
        follower1.setMaster(false);
        follower1.setActive(true);
        credentialsRepository.save(follower1);
        logger.info("✓ Follower client created: SOAR1210");

        // Follower Client 2 - SOAR1439
        ClientCredentials follower2 = new ClientCredentials();
        follower2.setClientCode("SOAR1439");
        follower2.setUserId("soar1439");
        follower2.setPassword("Darshan#9871");
        follower2.setApiKey("ungwELPmGuYHsqEG");
        follower2.setAuthorization("bc98d05ea3f8456fa41dd5d42a753055_M");
        follower2.setTwoFa("18/10/1988");
        follower2.setTotpSecret(""); // Add TOTP secret if available
        follower2.setMaster(false);
        follower2.setActive(true);
        credentialsRepository.save(follower2);
        logger.info("✓ Follower client created: SOAR1439");

        logger.info("Database initialization completed! Total clients: {}", 
            credentialsRepository.count());
    }
}

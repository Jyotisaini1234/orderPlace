package com.broker.repository;

import com.broker.model.ClientCredentials;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ClientCredentialsRepository extends MongoRepository<ClientCredentials, String> {
    
    Optional<ClientCredentials> findByClientCode(String clientCode);
    
    boolean existsByClientCode(String clientCode);
    
    @Query("{ 'isActive': true }")
    List<ClientCredentials> findAllActiveClients();
    
    @Query("{ 'isMaster': true }")
    List<ClientCredentials> findByIsMasterTrue();
    
    @Query("{ 'isActive': true, 'isMaster': false }")
    List<ClientCredentials> findAllActiveFollowers();
}
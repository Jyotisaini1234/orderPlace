package com.tradeAuto.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import com.tradeAuto.model.ClientCredentials;

@Repository
public interface ClientCredentialsRepository extends MongoRepository<ClientCredentials, String> {
    
    Optional<ClientCredentials> findByClientCode(String clientCode);
    
    Optional<ClientCredentials> findByUserId(String userId);
    
    List<ClientCredentials> findByIsActiveTrue();
    
    List<ClientCredentials> findByIsMasterTrue();
    
    @Query("{ 'is_active': true, 'is_master': false }")
    List<ClientCredentials> findAllActiveFollowers();
    
    @Query("{ 'is_active': true }")
    List<ClientCredentials> findAllActiveClients();
    
    boolean existsByClientCode(String clientCode);
}
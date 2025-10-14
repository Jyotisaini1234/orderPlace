package com.broker.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.broker.model.ClientMapping;

@Repository
public interface ClientMappingRepository extends MongoRepository<ClientMapping, String> {
    
    Optional<ClientMapping> findByMasterClient(String masterClient);
    
    Optional<ClientMapping> findByMasterClientAndIsActive(String masterClient, boolean isActive);
    
    List<ClientMapping> findByIsActive(boolean isActive);
    
    boolean existsByMasterClient(String masterClient);
}

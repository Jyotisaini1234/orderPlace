package com.broker.repository;

// import org.springframework.data.mongodb.repository.MongoRepository;
// import org.springframework.stereotype.Repository;

// import com.broker.model.TradeLog;

// import java.util.List;

// @Repository
// public interface TradeLogRepository extends MongoRepository<TradeLog, String> {
    
//     List<TradeLog> findByMasterClient(String masterClient);
    
//     List<TradeLog> findByReplicatedClient(String replicatedClient);
    
//     List<TradeLog> findByStatus(String status);
    
//     List<TradeLog> findTop10ByOrderByTimestampDesc();
    
//     List<TradeLog> findByMasterClientAndStatus(String masterClient, String status);
// }





import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.broker.model.TradeLog;

import java.time.LocalDateTime;
import java.util.List;


@Repository
public interface TradeLogRepository extends JpaRepository<TradeLog, Long> {

    List<TradeLog> findByMasterClient(String masterClient);
    
    List<TradeLog> findByReplicatedClient(String replicatedClient);

    List<TradeLog> findByStatus(String status);
 
    @Query("SELECT t FROM TradeLog t WHERE t.masterClient = :masterClient " +
           "AND t.createdAt BETWEEN :startDate AND :endDate " +
           "ORDER BY t.createdAt DESC")
    List<TradeLog> findByMasterClientAndDateRange(
        @Param("masterClient") String masterClient,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    @Query("SELECT t FROM TradeLog t WHERE t.replicatedClient = :replicatedClient " +
           "AND t.status = :status ORDER BY t.createdAt DESC")
    List<TradeLog> findByReplicatedClientAndStatus(
        @Param("replicatedClient") String replicatedClient,
        @Param("status") String status
    );

    @Query("SELECT COUNT(t) FROM TradeLog t WHERE t.masterClient = :masterClient " + "AND t.status = 'SUCCESS' AND t.createdAt >= :date")
    Long countSuccessfulTradesByMasterClientSince(
        @Param("masterClient") String masterClient,
        @Param("date") LocalDateTime date
    );

    List<TradeLog> findBySymbolToken(Integer symbolToken);

    @Query("SELECT t FROM TradeLog t ORDER BY t.createdAt DESC")
    List<TradeLog> findLatestTrades();
    
    @Query("SELECT t FROM TradeLog t WHERE t.status IN ('FAILURE', 'ERROR') " +"ORDER BY t.createdAt DESC")
    List<TradeLog> findFailedTrades();
}


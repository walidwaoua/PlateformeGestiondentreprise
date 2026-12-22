package org.example.plateformegestiondentreprise.stock.repositories;

import java.util.Optional;

import org.example.plateformegestiondentreprise.stock.entities.StockItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StockRepository extends JpaRepository<StockItem, Long> {

    @Query("select sum(stock.quantity - stock.reservedQuantity) from StockItem stock where stock.sku = :sku")
    Optional<Long> findAvailableQuantityBySku(@Param("sku") String sku);
}

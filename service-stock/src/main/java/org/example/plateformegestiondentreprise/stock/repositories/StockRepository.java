package org.example.plateformegestiondentreprise.stock.repositories;

import org.example.plateformegestiondentreprise.stock.entities.StockItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockRepository extends JpaRepository<StockItem, String> {
}

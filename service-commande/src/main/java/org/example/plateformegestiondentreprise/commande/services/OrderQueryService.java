package org.example.plateformegestiondentreprise.commande.services;

import java.util.List;
import org.example.plateformegestiondentreprise.commande.dtos.OrderSummaryResponse;
import org.example.plateformegestiondentreprise.commande.repositories.OrderQueryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderQueryService {

    private final OrderQueryRepository repository;

    public OrderQueryService(OrderQueryRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<OrderSummaryResponse> findOrders() {
        return repository.findOrders();
    }
}

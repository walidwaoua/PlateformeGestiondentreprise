package org.example.plateformegestiondentreprise.stock.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.example.plateformegestiondentreprise.stock.dtos.StockDashboardResponse;
import org.example.plateformegestiondentreprise.stock.dtos.StockEntryRequest;
import org.example.plateformegestiondentreprise.stock.dtos.StockMovementDayResponse;
import org.example.plateformegestiondentreprise.stock.exceptions.StockNotFoundException;
import org.example.plateformegestiondentreprise.stock.repositories.StockDashboardRepository;
import org.example.plateformegestiondentreprise.stock.repositories.StockRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StockDashboardService {

    private final StockDashboardRepository dashboardRepository;
    private final StockRepository stockRepository;

    public StockDashboardService(StockDashboardRepository dashboardRepository, StockRepository stockRepository) {
        this.dashboardRepository = dashboardRepository;
        this.stockRepository = stockRepository;
    }

    @Transactional(readOnly = true)
    public StockDashboardResponse readDashboard() {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDate start = today.minusDays(6);
        Map<LocalDate, StockMovementDayResponse> observed = dashboardRepository.findMovements(start, today.plusDays(1))
                .stream().collect(Collectors.toMap(StockMovementDayResponse::date, Function.identity()));
        var days = start.datesUntil(today.plusDays(1))
                .map(date -> observed.getOrDefault(date, new StockMovementDayResponse(date, 0, 0)))
                .toList();
        return new StockDashboardResponse(dashboardRepository.findPositions(), days);
    }

    @Transactional
    public void registerEntry(StockEntryRequest request, String actor) {
        var stock = stockRepository.findForUpdate(request.stockId()).orElseThrow(StockNotFoundException::new);
        try {
            stock.addQuantity(request.quantity());
        } catch (ArithmeticException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La quantité totale dépasse la limite autorisée");
        }
        dashboardRepository.recordEntry(request.stockId(), request.quantity(), LocalDateTime.now(ZoneOffset.UTC), actor);
    }
}

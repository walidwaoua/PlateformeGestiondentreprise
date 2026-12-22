package org.example.plateformegestiondentreprise.analytics.dtos;

import java.time.LocalDate;

public record MovementDay(LocalDate date, long incoming, long outgoing) {
}

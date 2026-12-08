package com.airline.management.service.impl;

import com.airline.management.dto.DashboardSummaryDto;
import com.airline.management.repository.interfaces.CancelRepository;
import com.airline.management.repository.interfaces.FlightRepository;
import com.airline.management.repository.interfaces.PassengerRepository;
import com.airline.management.repository.interfaces.ReservationRepository;
import com.airline.management.service.interfaces.DashboardService;
import org.springframework.stereotype.Service;

/**
 * Service implementation computing simple live dashboard summary counters.
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    private final FlightRepository flightRepository;
    private final PassengerRepository passengerRepository;
    private final ReservationRepository reservationRepository;
    private final CancelRepository cancelRepository;

    public DashboardServiceImpl(
            FlightRepository flightRepository,
            PassengerRepository passengerRepository,
            ReservationRepository reservationRepository,
            CancelRepository cancelRepository) {
        this.flightRepository = flightRepository;
        this.passengerRepository = passengerRepository;
        this.reservationRepository = reservationRepository;
        this.cancelRepository = cancelRepository;
    }

    @Override
    public DashboardSummaryDto getSummary() {
        DashboardSummaryDto dto = new DashboardSummaryDto();
        dto.setTotalFlights(flightRepository.countAll());
        dto.setTotalCustomers(passengerRepository.countAll());
        dto.setActiveReservations(reservationRepository.countAll());
        dto.setCancelledTickets(cancelRepository.countAll());
        return dto;
    }
}

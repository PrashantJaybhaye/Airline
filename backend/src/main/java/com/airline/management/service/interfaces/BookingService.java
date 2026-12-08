package com.airline.management.service.interfaces;

import com.airline.management.dto.ReservationDto;
import java.util.List;

/**
 * Service interface for flight booking and journey lookup operations.
 */
public interface BookingService {

    ReservationDto bookFlight(ReservationDto bookingRequest);

    List<ReservationDto> getAllReservations();

    ReservationDto getReservationByPnr(String pnr);
}

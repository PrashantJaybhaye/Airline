package com.airline.management.service.interfaces;

import com.airline.management.dto.FlightDto;
import java.util.List;

/**
 * Service interface for flight schedules and route queries.
 */
public interface FlightService {

    List<FlightDto> getAllFlights();

    List<FlightDto> searchFlights(String source, String destination);

    List<String> getDistinctSources();

    List<String> getDistinctDestinations();

    FlightDto addFlight(FlightDto flightDto);
}

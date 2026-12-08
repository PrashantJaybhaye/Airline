package com.airline.management.repository.interfaces;

import com.airline.management.entity.FlightEntity;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for flight schedule and route queries.
 */
public interface FlightRepository {

    List<FlightEntity> findAll();

    Optional<FlightEntity> findByFlightCode(String flightCode);

    List<FlightEntity> findByRoute(String source, String destination);

    List<String> findDistinctSources();

    List<String> findDistinctDestinations();

    void save(FlightEntity flight);

    long countAll();
}

package com.airline.management.repository.impl;

import com.airline.management.entity.FlightEntity;
import com.airline.management.repository.interfaces.FlightRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

/**
 * JDBC repository implementation for the existing MySQL `flight` table.
 */
@Repository
public class FlightRepositoryImpl implements FlightRepository {

    private static final RowMapper<FlightEntity> ROW_MAPPER = (rs, rowNum) -> {
        FlightEntity entity = new FlightEntity();
        entity.setFlightCode(rs.getString("f_code"));
        entity.setFlightName(rs.getString("f_name"));
        entity.setSource(rs.getString("source"));
        entity.setDestination(rs.getString("destination"));
        return entity;
    };

    private final JdbcTemplate jdbcTemplate;

    public FlightRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<FlightEntity> findAll() {
        String sql = "SELECT f_code, f_name, source, destination FROM flight ORDER BY f_code";
        return jdbcTemplate.query(sql, ROW_MAPPER);
    }

    @Override
    public Optional<FlightEntity> findByFlightCode(String flightCode) {
        String sql = "SELECT f_code, f_name, source, destination FROM flight WHERE f_code = ?";
        List<FlightEntity> results = jdbcTemplate.query(sql, ROW_MAPPER, flightCode);
        return results.stream().findFirst();
    }

    @Override
    public List<FlightEntity> findByRoute(String source, String destination) {
        String sql = "SELECT f_code, f_name, source, destination FROM flight WHERE LOWER(source) = LOWER(?) AND LOWER(destination) = LOWER(?)";
        return jdbcTemplate.query(sql, ROW_MAPPER, source, destination);
    }

    @Override
    public List<String> findDistinctSources() {
        return jdbcTemplate.queryForList("SELECT DISTINCT source FROM flight ORDER BY source", String.class);
    }

    @Override
    public List<String> findDistinctDestinations() {
        return jdbcTemplate.queryForList("SELECT DISTINCT destination FROM flight ORDER BY destination", String.class);
    }

    @Override
    public void save(FlightEntity flight) {
        String sql = "INSERT INTO flight (f_code, f_name, source, destination) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql, flight.getFlightCode(), flight.getFlightName(), flight.getSource(), flight.getDestination());
    }

    @Override
    public long countAll() {
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM flight", Long.class);
        return count != null ? count : 0L;
    }
}

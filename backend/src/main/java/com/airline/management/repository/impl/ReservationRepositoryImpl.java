package com.airline.management.repository.impl;

import com.airline.management.entity.ReservationEntity;
import com.airline.management.repository.interfaces.ReservationRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

/**
 * JDBC repository implementation for the existing MySQL `reservation` table.
 */
@Repository
public class ReservationRepositoryImpl implements ReservationRepository {

    private static final RowMapper<ReservationEntity> ROW_MAPPER = (rs, rowNum) -> {
        ReservationEntity entity = new ReservationEntity();
        entity.setPnr(rs.getString("PNR"));
        entity.setTicket(rs.getString("TICKET"));
        entity.setAadhar(rs.getString("aadhar"));
        entity.setName(rs.getString("name"));
        entity.setNationality(rs.getString("nationality"));
        entity.setFlightName(rs.getString("flightname"));
        entity.setFlightCode(rs.getString("flightcode"));
        entity.setSource(rs.getString("src"));
        entity.setDestination(rs.getString("dest"));
        entity.setTravelDate(rs.getString("ddate"));
        return entity;
    };

    private final JdbcTemplate jdbcTemplate;

    public ReservationRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void save(ReservationEntity reservation) {
        String sql = "INSERT INTO reservation (PNR, TICKET, aadhar, name, nationality, flightname, flightcode, src, dest, ddate) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(
                sql,
                reservation.getPnr(),
                reservation.getTicket(),
                reservation.getAadhar(),
                reservation.getName(),
                reservation.getNationality(),
                reservation.getFlightName(),
                reservation.getFlightCode(),
                reservation.getSource(),
                reservation.getDestination(),
                reservation.getTravelDate());
    }

    @Override
    public List<ReservationEntity> findAll() {
        String sql = "SELECT PNR, TICKET, aadhar, name, nationality, flightname, flightcode, src, dest, ddate FROM reservation";
        return jdbcTemplate.query(sql, ROW_MAPPER);
    }

    @Override
    public Optional<ReservationEntity> findByPnr(String pnr) {
        String sql = "SELECT PNR, TICKET, aadhar, name, nationality, flightname, flightcode, src, dest, ddate FROM reservation WHERE PNR = ?";
        List<ReservationEntity> results = jdbcTemplate.query(sql, ROW_MAPPER, pnr);
        return results.stream().findFirst();
    }

    @Override
    public int deleteByPnr(String pnr) {
        return jdbcTemplate.update("DELETE FROM reservation WHERE PNR = ?", pnr);
    }

    @Override
    public long countAll() {
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM reservation", Long.class);
        return count != null ? count : 0L;
    }
}

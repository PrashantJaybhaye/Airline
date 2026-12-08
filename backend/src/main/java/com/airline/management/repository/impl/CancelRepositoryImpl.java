package com.airline.management.repository.impl;

import com.airline.management.entity.CancelEntity;
import com.airline.management.repository.interfaces.CancelRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

/**
 * JDBC repository implementation for the existing MySQL `cancel` table.
 */
@Repository
public class CancelRepositoryImpl implements CancelRepository {

    private static final RowMapper<CancelEntity> ROW_MAPPER = (rs, rowNum) -> {
        CancelEntity entity = new CancelEntity();
        entity.setPnr(rs.getString("pnr"));
        entity.setName(rs.getString("name"));
        entity.setCancelNo(rs.getString("cancelno"));
        entity.setFlightCode(rs.getString("fcode"));
        entity.setTravelDate(rs.getString("ddate"));
        return entity;
    };

    private final JdbcTemplate jdbcTemplate;

    public CancelRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void save(CancelEntity cancel) {
        String sql = "INSERT INTO cancel (pnr, name, cancelno, fcode, ddate) VALUES (?, ?, ?, ?, ?)";
        jdbcTemplate.update(
                sql,
                cancel.getPnr(),
                cancel.getName(),
                cancel.getCancelNo(),
                cancel.getFlightCode(),
                cancel.getTravelDate());
    }

    @Override
    public List<CancelEntity> findAll() {
        String sql = "SELECT pnr, name, cancelno, fcode, ddate FROM cancel";
        return jdbcTemplate.query(sql, ROW_MAPPER);
    }

    @Override
    public Optional<CancelEntity> findByPnr(String pnr) {
        String sql = "SELECT pnr, name, cancelno, fcode, ddate FROM cancel WHERE pnr = ?";
        List<CancelEntity> results = jdbcTemplate.query(sql, ROW_MAPPER, pnr);
        return results.stream().findFirst();
    }

    @Override
    public long countAll() {
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM cancel", Long.class);
        return count != null ? count : 0L;
    }
}

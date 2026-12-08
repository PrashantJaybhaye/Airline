package com.airline.management.repository.impl;

import com.airline.management.entity.PassengerEntity;
import com.airline.management.repository.interfaces.PassengerRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

/**
 * JDBC repository implementation for the existing MySQL `passenger` table.
 */
@Repository
public class PassengerRepositoryImpl implements PassengerRepository {

    private static final RowMapper<PassengerEntity> ROW_MAPPER = (rs, rowNum) -> {
        PassengerEntity entity = new PassengerEntity();
        entity.setName(rs.getString("name"));
        entity.setNationality(rs.getString("nationality"));
        entity.setPhone(rs.getString("phone"));
        entity.setAddress(rs.getString("address"));
        entity.setAadhar(rs.getString("aadhar"));
        entity.setGender(rs.getString("gender"));
        return entity;
    };

    private final JdbcTemplate jdbcTemplate;

    public PassengerRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void save(PassengerEntity passenger) {
        String sql = "INSERT INTO passenger (name, nationality, phone, address, aadhar, gender) VALUES (?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(
                sql,
                passenger.getName(),
                passenger.getNationality(),
                passenger.getPhone(),
                passenger.getAddress(),
                passenger.getAadhar(),
                passenger.getGender());
    }

    @Override
    public List<PassengerEntity> findAll() {
        String sql = "SELECT name, nationality, phone, address, aadhar, gender FROM passenger";
        return jdbcTemplate.query(sql, ROW_MAPPER);
    }

    @Override
    public Optional<PassengerEntity> findByAadhar(String aadhar) {
        String sql = "SELECT name, nationality, phone, address, aadhar, gender FROM passenger WHERE aadhar = ?";
        List<PassengerEntity> results = jdbcTemplate.query(sql, ROW_MAPPER, aadhar);
        return results.stream().findFirst();
    }

    @Override
    public long countAll() {
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM passenger", Long.class);
        return count != null ? count : 0L;
    }
}

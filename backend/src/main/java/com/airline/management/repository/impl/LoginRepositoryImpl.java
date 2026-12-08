package com.airline.management.repository.impl;

import com.airline.management.entity.LoginEntity;
import com.airline.management.repository.interfaces.LoginRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

/**
 * JDBC repository implementation querying the existing MySQL `login` table.
 */
@Repository
public class LoginRepositoryImpl implements LoginRepository {

    private static final RowMapper<LoginEntity> ROW_MAPPER = (rs, rowNum) -> {
        LoginEntity entity = new LoginEntity();
        entity.setUsername(rs.getString("username"));
        entity.setPassword(rs.getString("password"));
        return entity;
    };

    private final JdbcTemplate jdbcTemplate;

    public LoginRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<LoginEntity> findByUsernameAndPassword(String username, String password) {
        String sql = "SELECT username, password FROM login WHERE username = ? AND password = ?";
        List<LoginEntity> results = jdbcTemplate.query(sql, ROW_MAPPER, username, password);
        return results.stream().findFirst();
    }
}

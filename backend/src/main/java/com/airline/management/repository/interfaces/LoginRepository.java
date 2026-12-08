package com.airline.management.repository.interfaces;

import com.airline.management.entity.LoginEntity;
import java.util.Optional;

/**
 * Repository interface for authenticating against the `login` table.
 */
public interface LoginRepository {

    Optional<LoginEntity> findByUsernameAndPassword(String username, String password);
}

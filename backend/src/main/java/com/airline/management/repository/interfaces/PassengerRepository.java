package com.airline.management.repository.interfaces;

import com.airline.management.entity.PassengerEntity;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for passenger persistence operations.
 */
public interface PassengerRepository {

    void save(PassengerEntity passenger);

    List<PassengerEntity> findAll();

    Optional<PassengerEntity> findByAadhar(String aadhar);

    long countAll();
}

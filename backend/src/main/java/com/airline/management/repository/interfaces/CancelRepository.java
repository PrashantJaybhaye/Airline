package com.airline.management.repository.interfaces;

import com.airline.management.entity.CancelEntity;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for ticket cancellation records.
 */
public interface CancelRepository {

    void save(CancelEntity cancel);

    List<CancelEntity> findAll();

    Optional<CancelEntity> findByPnr(String pnr);

    long countAll();
}

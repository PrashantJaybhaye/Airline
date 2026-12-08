package com.airline.management.repository.interfaces;

import com.airline.management.entity.ReservationEntity;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for flight reservation persistence.
 */
public interface ReservationRepository {

    void save(ReservationEntity reservation);

    List<ReservationEntity> findAll();

    Optional<ReservationEntity> findByPnr(String pnr);

    int deleteByPnr(String pnr);

    long countAll();
}

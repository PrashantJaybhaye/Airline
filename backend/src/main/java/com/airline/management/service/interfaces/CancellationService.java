package com.airline.management.service.interfaces;

import com.airline.management.dto.CancelDto;
import java.util.List;

/**
 * Service interface for ticket cancellation operations.
 */
public interface CancellationService {

    CancelDto cancelTicket(String pnr);

    List<CancelDto> getAllCancellations();
}

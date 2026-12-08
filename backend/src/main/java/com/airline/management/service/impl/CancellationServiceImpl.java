package com.airline.management.service.impl;

import com.airline.management.constant.ErrorCodeEnum;
import com.airline.management.dto.CancelDto;
import com.airline.management.entity.CancelEntity;
import com.airline.management.entity.ReservationEntity;
import com.airline.management.exception.AirlineException;
import com.airline.management.repository.interfaces.CancelRepository;
import com.airline.management.repository.interfaces.ReservationRepository;
import com.airline.management.service.helper.BookingLookupHelper;
import com.airline.management.service.helper.BookingTokenPrototype;
import com.airline.management.service.interfaces.CancellationService;
import com.airline.management.util.CommonUtil;
import java.util.List;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service implementation for cancelling reservations and recording cancellation history.
 */
@Service
public class CancellationServiceImpl implements CancellationService {

    private final ReservationRepository reservationRepository;
    private final CancelRepository cancelRepository;
    private final BookingLookupHelper bookingLookupHelper;
    private final ModelMapper modelMapper;

    public CancellationServiceImpl(
            ReservationRepository reservationRepository,
            CancelRepository cancelRepository,
            BookingLookupHelper bookingLookupHelper,
            ModelMapper modelMapper) {
        this.reservationRepository = reservationRepository;
        this.cancelRepository = cancelRepository;
        this.bookingLookupHelper = bookingLookupHelper;
        this.modelMapper = modelMapper;
    }

    @Override
    @Transactional
    public CancelDto cancelTicket(String pnr) {
        String cleanPnr = CommonUtil.safeTrim(pnr);
        ReservationEntity reservation = reservationRepository.findByPnr(cleanPnr)
                .orElseThrow(() -> new AirlineException(
                        ErrorCodeEnum.RESERVATION_NOT_FOUND,
                        "No reservation found for PNR: " + cleanPnr));

        BookingTokenPrototype tokenContext = bookingLookupHelper.acquireFreshTokenContext();

        CancelEntity cancelEntity = new CancelEntity();
        cancelEntity.setPnr(reservation.getPnr());
        cancelEntity.setName(reservation.getName());
        cancelEntity.setCancelNo(tokenContext.generateCancellationNumber());
        cancelEntity.setFlightCode(reservation.getFlightCode());
        cancelEntity.setTravelDate(reservation.getTravelDate());

        cancelRepository.save(cancelEntity);
        reservationRepository.deleteByPnr(cleanPnr);

        CancelDto result = modelMapper.map(cancelEntity, CancelDto.class);
        result.setLookupPrototypeId(tokenContext.getPrototypeInstanceId());
        result.setGeneratedAt(tokenContext.getGeneratedAt());
        return result;
    }

    @Override
    public List<CancelDto> getAllCancellations() {
        return cancelRepository.findAll().stream()
                .map(entity -> modelMapper.map(entity, CancelDto.class))
                .toList();
    }
}

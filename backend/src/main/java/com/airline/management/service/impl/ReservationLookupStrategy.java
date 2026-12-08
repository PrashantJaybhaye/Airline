package com.airline.management.service.impl;

import com.airline.management.constant.Constant;
import com.airline.management.constant.ErrorCodeEnum;
import com.airline.management.dto.ReservationDto;
import com.airline.management.entity.ReservationEntity;
import com.airline.management.exception.AirlineException;
import com.airline.management.repository.interfaces.ReservationRepository;
import com.airline.management.service.interfaces.LookupStrategy;
import com.airline.management.util.CommonUtil;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

/**
 * Spring bean registered as "RESERVATION" for DI map and ApplicationContext lookup.
 */
@Component(Constant.LOOKUP_RESERVATION)
public class ReservationLookupStrategy implements LookupStrategy {

    private final ReservationRepository reservationRepository;
    private final ModelMapper modelMapper;

    public ReservationLookupStrategy(ReservationRepository reservationRepository, ModelMapper modelMapper) {
        this.reservationRepository = reservationRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public String getLookupType() {
        return Constant.LOOKUP_RESERVATION;
    }

    @Override
    public Object lookupByKey(String key) {
        String pnr = CommonUtil.safeTrim(key);
        ReservationEntity entity = reservationRepository.findByPnr(pnr)
                .orElseThrow(() -> new AirlineException(
                        ErrorCodeEnum.RESERVATION_NOT_FOUND,
                        "No reservation found for PNR: " + pnr));
        return modelMapper.map(entity, ReservationDto.class);
    }
}

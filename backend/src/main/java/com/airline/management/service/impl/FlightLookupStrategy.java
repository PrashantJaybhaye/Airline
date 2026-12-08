package com.airline.management.service.impl;

import com.airline.management.constant.Constant;
import com.airline.management.constant.ErrorCodeEnum;
import com.airline.management.dto.FlightDto;
import com.airline.management.entity.FlightEntity;
import com.airline.management.exception.AirlineException;
import com.airline.management.repository.interfaces.FlightRepository;
import com.airline.management.service.interfaces.LookupStrategy;
import com.airline.management.util.CommonUtil;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

/**
 * Spring bean registered as "FLIGHT" for DI map and ApplicationContext lookup.
 */
@Component(Constant.LOOKUP_FLIGHT)
public class FlightLookupStrategy implements LookupStrategy {

    private final FlightRepository flightRepository;
    private final ModelMapper modelMapper;

    public FlightLookupStrategy(FlightRepository flightRepository, ModelMapper modelMapper) {
        this.flightRepository = flightRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public String getLookupType() {
        return Constant.LOOKUP_FLIGHT;
    }

    @Override
    public Object lookupByKey(String key) {
        String flightCode = CommonUtil.safeTrim(key);
        FlightEntity entity = flightRepository.findByFlightCode(flightCode)
                .orElseThrow(() -> new AirlineException(
                        ErrorCodeEnum.FLIGHT_NOT_FOUND,
                        "No flight found for code: " + flightCode));
        return modelMapper.map(entity, FlightDto.class);
    }
}

package com.airline.management.service.impl;

import com.airline.management.constant.Constant;
import com.airline.management.constant.ErrorCodeEnum;
import com.airline.management.dto.PassengerDto;
import com.airline.management.entity.PassengerEntity;
import com.airline.management.exception.AirlineException;
import com.airline.management.repository.interfaces.PassengerRepository;
import com.airline.management.service.interfaces.LookupStrategy;
import com.airline.management.util.CommonUtil;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

/**
 * Spring bean registered as "PASSENGER" for DI map and ApplicationContext lookup.
 */
@Component(Constant.LOOKUP_PASSENGER)
public class PassengerLookupStrategy implements LookupStrategy {

    private final PassengerRepository passengerRepository;
    private final ModelMapper modelMapper;

    public PassengerLookupStrategy(PassengerRepository passengerRepository, ModelMapper modelMapper) {
        this.passengerRepository = passengerRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public String getLookupType() {
        return Constant.LOOKUP_PASSENGER;
    }

    @Override
    public Object lookupByKey(String key) {
        String aadhar = CommonUtil.safeTrim(key);
        PassengerEntity entity = passengerRepository.findByAadhar(aadhar)
                .orElseThrow(() -> new AirlineException(
                        ErrorCodeEnum.CUSTOMER_NOT_FOUND,
                        "No passenger found for Aadhar: " + aadhar));
        return modelMapper.map(entity, PassengerDto.class);
    }
}

package com.airline.management.service.impl;

import com.airline.management.constant.Constant;
import com.airline.management.constant.ErrorCodeEnum;
import com.airline.management.dto.CancelDto;
import com.airline.management.entity.CancelEntity;
import com.airline.management.exception.AirlineException;
import com.airline.management.repository.interfaces.CancelRepository;
import com.airline.management.service.interfaces.LookupStrategy;
import com.airline.management.util.CommonUtil;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

/**
 * Spring bean registered as "CANCELLATION" for DI map and ApplicationContext lookup.
 */
@Component(Constant.LOOKUP_CANCELLATION)
public class CancellationLookupStrategy implements LookupStrategy {

    private final CancelRepository cancelRepository;
    private final ModelMapper modelMapper;

    public CancellationLookupStrategy(CancelRepository cancelRepository, ModelMapper modelMapper) {
        this.cancelRepository = cancelRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public String getLookupType() {
        return Constant.LOOKUP_CANCELLATION;
    }

    @Override
    public Object lookupByKey(String key) {
        String pnr = CommonUtil.safeTrim(key);
        CancelEntity entity = cancelRepository.findByPnr(pnr)
                .orElseThrow(() -> new AirlineException(
                        ErrorCodeEnum.CANCELLATION_NOT_FOUND,
                        "No cancellation found for PNR: " + pnr));
        return modelMapper.map(entity, CancelDto.class);
    }
}

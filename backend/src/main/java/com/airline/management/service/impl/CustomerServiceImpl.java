package com.airline.management.service.impl;

import com.airline.management.constant.ErrorCodeEnum;
import com.airline.management.dto.PassengerDto;
import com.airline.management.entity.PassengerEntity;
import com.airline.management.exception.AirlineException;
import com.airline.management.repository.interfaces.PassengerRepository;
import com.airline.management.service.interfaces.CustomerService;
import com.airline.management.util.CommonUtil;
import java.util.List;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

/**
 * Service implementation for passenger/customer management.
 */
@Service
public class CustomerServiceImpl implements CustomerService {

    private final PassengerRepository passengerRepository;
    private final ModelMapper modelMapper;

    public CustomerServiceImpl(PassengerRepository passengerRepository, ModelMapper modelMapper) {
        this.passengerRepository = passengerRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public PassengerDto addCustomer(PassengerDto passengerDto) {
        String aadhar = CommonUtil.safeTrim(passengerDto.getAadhar());
        if (passengerRepository.findByAadhar(aadhar).isPresent()) {
            throw new AirlineException(
                    ErrorCodeEnum.DUPLICATE_CUSTOMER,
                    "Customer already exists for Aadhar: " + aadhar);
        }

        PassengerEntity entity = modelMapper.map(passengerDto, PassengerEntity.class);
        entity.setAadhar(aadhar);
        entity.setName(CommonUtil.safeTrim(entity.getName()));
        entity.setNationality(CommonUtil.safeTrim(entity.getNationality()));
        entity.setPhone(CommonUtil.safeTrim(entity.getPhone()));
        entity.setAddress(CommonUtil.safeTrim(entity.getAddress()));
        entity.setGender(CommonUtil.safeTrim(entity.getGender()));

        passengerRepository.save(entity);
        return modelMapper.map(entity, PassengerDto.class);
    }

    @Override
    public List<PassengerDto> getAllCustomers() {
        return passengerRepository.findAll().stream()
                .map(entity -> modelMapper.map(entity, PassengerDto.class))
                .toList();
    }

    @Override
    public PassengerDto getCustomerByAadhar(String aadhar) {
        String cleanAadhar = CommonUtil.safeTrim(aadhar);
        PassengerEntity entity = passengerRepository.findByAadhar(cleanAadhar)
                .orElseThrow(() -> new AirlineException(
                        ErrorCodeEnum.CUSTOMER_NOT_FOUND,
                        "No customer found for Aadhar: " + cleanAadhar));
        return modelMapper.map(entity, PassengerDto.class);
    }
}

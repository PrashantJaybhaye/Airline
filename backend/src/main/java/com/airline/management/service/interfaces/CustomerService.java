package com.airline.management.service.interfaces;

import com.airline.management.dto.PassengerDto;
import java.util.List;

/**
 * Service interface for customer/passenger operations.
 */
public interface CustomerService {

    PassengerDto addCustomer(PassengerDto passengerDto);

    List<PassengerDto> getAllCustomers();

    PassengerDto getCustomerByAadhar(String aadhar);
}

package com.airline.management.controller;

import com.airline.management.constant.Constant;
import com.airline.management.dto.PassengerDto;
import com.airline.management.pojo.req.CustomerRequestPojo;
import com.airline.management.pojo.res.ApiResponsePojo;
import com.airline.management.pojo.res.CustomerResponsePojo;
import com.airline.management.service.interfaces.CustomerService;
import jakarta.validation.Valid;
import java.util.List;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for adding and fetching passenger/customer records.
 */
@RestController
@RequestMapping(Constant.API_BASE + "/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final ModelMapper modelMapper;

    public CustomerController(CustomerService customerService, ModelMapper modelMapper) {
        this.customerService = customerService;
        this.modelMapper = modelMapper;
    }

    @PostMapping
    public ResponseEntity<ApiResponsePojo<CustomerResponsePojo>> addCustomer(
            @Valid @RequestBody CustomerRequestPojo request) {
        PassengerDto requestDto = modelMapper.map(request, PassengerDto.class);
        PassengerDto savedDto = customerService.addCustomer(requestDto);
        CustomerResponsePojo response = modelMapper.map(savedDto, CustomerResponsePojo.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponsePojo.ok("Customer details added successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponsePojo<List<CustomerResponsePojo>>> getAllCustomers() {
        List<CustomerResponsePojo> customers = customerService.getAllCustomers().stream()
                .map(dto -> modelMapper.map(dto, CustomerResponsePojo.class))
                .toList();
        return ResponseEntity.ok(ApiResponsePojo.ok("Customers fetched", customers));
    }

    @GetMapping("/{aadhar}")
    public ResponseEntity<ApiResponsePojo<CustomerResponsePojo>> getCustomerByAadhar(
            @PathVariable String aadhar) {
        PassengerDto dto = customerService.getCustomerByAadhar(aadhar);
        CustomerResponsePojo response = modelMapper.map(dto, CustomerResponsePojo.class);
        return ResponseEntity.ok(ApiResponsePojo.ok("Customer found", response));
    }
}

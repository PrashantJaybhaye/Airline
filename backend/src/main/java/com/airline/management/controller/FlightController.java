package com.airline.management.controller;

import com.airline.management.constant.Constant;
import com.airline.management.dto.FlightDto;
import com.airline.management.pojo.req.FlightRequestPojo;
import com.airline.management.pojo.res.ApiResponsePojo;
import com.airline.management.pojo.res.FlightResponsePojo;
import com.airline.management.pojo.res.FlightRoutesResponsePojo;
import com.airline.management.service.interfaces.FlightService;
import jakarta.validation.Valid;
import java.util.List;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for flight information and route queries.
 */
@RestController
@RequestMapping(Constant.API_BASE + "/flights")
public class FlightController {

    private final FlightService flightService;
    private final ModelMapper modelMapper;

    public FlightController(FlightService flightService, ModelMapper modelMapper) {
        this.flightService = flightService;
        this.modelMapper = modelMapper;
    }

    @GetMapping
    public ResponseEntity<ApiResponsePojo<List<FlightResponsePojo>>> getAllFlights() {
        List<FlightResponsePojo> flights = flightService.getAllFlights().stream()
                .map(dto -> modelMapper.map(dto, FlightResponsePojo.class))
                .toList();
        return ResponseEntity.ok(ApiResponsePojo.ok("Flights fetched", flights));
    }

    @GetMapping("/routes")
    public ResponseEntity<ApiResponsePojo<FlightRoutesResponsePojo>> getRoutes() {
        FlightRoutesResponsePojo routes = new FlightRoutesResponsePojo(
                flightService.getDistinctSources(),
                flightService.getDistinctDestinations());
        return ResponseEntity.ok(ApiResponsePojo.ok("Flight routes fetched", routes));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponsePojo<List<FlightResponsePojo>>> searchFlights(
            @RequestParam(required = false) String source,
            @RequestParam(required = false) String destination) {
        List<FlightResponsePojo> flights = flightService.searchFlights(source, destination).stream()
                .map(dto -> modelMapper.map(dto, FlightResponsePojo.class))
                .toList();
        return ResponseEntity.ok(ApiResponsePojo.ok("Matching flights fetched", flights));
    }

    @PostMapping
    public ResponseEntity<ApiResponsePojo<FlightResponsePojo>> addFlight(
            @Valid @RequestBody FlightRequestPojo request) {
        FlightDto requestDto = modelMapper.map(request, FlightDto.class);
        FlightDto savedDto = flightService.addFlight(requestDto);
        FlightResponsePojo response = modelMapper.map(savedDto, FlightResponsePojo.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponsePojo.ok("Flight added successfully", response));
    }
}

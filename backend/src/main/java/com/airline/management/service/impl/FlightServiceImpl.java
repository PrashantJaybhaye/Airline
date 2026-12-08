package com.airline.management.service.impl;

import com.airline.management.constant.ErrorCodeEnum;
import com.airline.management.dto.FlightDto;
import com.airline.management.entity.FlightEntity;
import com.airline.management.exception.AirlineException;
import com.airline.management.repository.interfaces.FlightRepository;
import com.airline.management.service.interfaces.FlightService;
import com.airline.management.util.CommonUtil;
import java.util.List;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

/**
 * Service implementation for flight listing, route discovery, and flight creation.
 */
@Service
public class FlightServiceImpl implements FlightService {

    private final FlightRepository flightRepository;
    private final ModelMapper modelMapper;

    public FlightServiceImpl(FlightRepository flightRepository, ModelMapper modelMapper) {
        this.flightRepository = flightRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public List<FlightDto> getAllFlights() {
        return flightRepository.findAll().stream()
                .map(entity -> modelMapper.map(entity, FlightDto.class))
                .toList();
    }

    @Override
    public List<FlightDto> searchFlights(String source, String destination) {
        String cleanSource = CommonUtil.safeTrim(source);
        String cleanDest = CommonUtil.safeTrim(destination);
        if (cleanSource.isEmpty() || cleanDest.isEmpty()) {
            return getAllFlights();
        }
        return flightRepository.findByRoute(cleanSource, cleanDest).stream()
                .map(entity -> modelMapper.map(entity, FlightDto.class))
                .toList();
    }

    @Override
    public List<String> getDistinctSources() {
        return flightRepository.findDistinctSources();
    }

    @Override
    public List<String> getDistinctDestinations() {
        return flightRepository.findDistinctDestinations();
    }

    @Override
    public FlightDto addFlight(FlightDto flightDto) {
        String flightCode = CommonUtil.safeTrim(flightDto.getFlightCode());
        if (flightRepository.findByFlightCode(flightCode).isPresent()) {
            throw new AirlineException(
                    ErrorCodeEnum.DUPLICATE_FLIGHT,
                    "Flight already exists with code: " + flightCode);
        }

        FlightEntity entity = modelMapper.map(flightDto, FlightEntity.class);
        entity.setFlightCode(flightCode);
        entity.setFlightName(CommonUtil.safeTrim(entity.getFlightName()));
        entity.setSource(CommonUtil.safeTrim(entity.getSource()));
        entity.setDestination(CommonUtil.safeTrim(entity.getDestination()));

        flightRepository.save(entity);
        return modelMapper.map(entity, FlightDto.class);
    }
}

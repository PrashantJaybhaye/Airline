package com.airline.management.service.impl;

import com.airline.management.constant.ErrorCodeEnum;
import com.airline.management.dto.ReservationDto;
import com.airline.management.entity.FlightEntity;
import com.airline.management.entity.PassengerEntity;
import com.airline.management.entity.ReservationEntity;
import com.airline.management.exception.AirlineException;
import com.airline.management.repository.interfaces.FlightRepository;
import com.airline.management.repository.interfaces.PassengerRepository;
import com.airline.management.repository.interfaces.ReservationRepository;
import com.airline.management.service.helper.BookingLookupHelper;
import com.airline.management.service.helper.BookingTokenPrototype;
import com.airline.management.service.interfaces.BookingService;
import com.airline.management.util.CommonUtil;
import java.util.List;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

/**
 * Service implementation for booking flights and fetching journey details.
 * Uses Constructor Dependency Injection + Spring @Lookup method injection.
 */
@Service
public class BookingServiceImpl implements BookingService {

    private final ReservationRepository reservationRepository;
    private final PassengerRepository passengerRepository;
    private final FlightRepository flightRepository;
    private final BookingLookupHelper bookingLookupHelper;
    private final ModelMapper modelMapper;

    public BookingServiceImpl(
            ReservationRepository reservationRepository,
            PassengerRepository passengerRepository,
            FlightRepository flightRepository,
            BookingLookupHelper bookingLookupHelper,
            ModelMapper modelMapper) {
        this.reservationRepository = reservationRepository;
        this.passengerRepository = passengerRepository;
        this.flightRepository = flightRepository;
        this.bookingLookupHelper = bookingLookupHelper;
        this.modelMapper = modelMapper;
    }

    @Override
    public ReservationDto bookFlight(ReservationDto bookingRequest) {
        String aadhar = CommonUtil.safeTrim(bookingRequest.getAadhar());
        PassengerEntity passenger = passengerRepository.findByAadhar(aadhar)
                .orElseThrow(() -> new AirlineException(
                        ErrorCodeEnum.CUSTOMER_NOT_FOUND,
                        "Customer not found for Aadhar: " + aadhar));

        FlightEntity flight = resolveFlight(bookingRequest);

        // Acquire a fresh prototype bean instance via Spring @Lookup method injection
        BookingTokenPrototype tokenContext = bookingLookupHelper.acquireFreshTokenContext();
        String pnr = generateUniquePnr(tokenContext);
        String ticket = tokenContext.generateTicketNumber();
        String formattedDate = CommonUtil.formatTravelDate(bookingRequest.getTravelDate());

        ReservationEntity entity = new ReservationEntity();
        entity.setPnr(pnr);
        entity.setTicket(ticket);
        entity.setAadhar(passenger.getAadhar());
        entity.setName(passenger.getName());
        entity.setNationality(passenger.getNationality());
        entity.setFlightName(flight.getFlightName());
        entity.setFlightCode(flight.getFlightCode());
        entity.setSource(flight.getSource());
        entity.setDestination(flight.getDestination());
        entity.setTravelDate(formattedDate);

        reservationRepository.save(entity);

        ReservationDto result = modelMapper.map(entity, ReservationDto.class);
        result.setLookupPrototypeId(tokenContext.getPrototypeInstanceId());
        result.setGeneratedAt(tokenContext.getGeneratedAt());
        return result;
    }

    @Override
    public List<ReservationDto> getAllReservations() {
        return reservationRepository.findAll().stream()
                .map(entity -> modelMapper.map(entity, ReservationDto.class))
                .toList();
    }

    @Override
    public ReservationDto getReservationByPnr(String pnr) {
        String cleanPnr = CommonUtil.safeTrim(pnr);
        ReservationEntity entity = reservationRepository.findByPnr(cleanPnr)
                .orElseThrow(() -> new AirlineException(
                        ErrorCodeEnum.RESERVATION_NOT_FOUND,
                        "No reservation found for PNR: " + cleanPnr));
        return modelMapper.map(entity, ReservationDto.class);
    }

    private FlightEntity resolveFlight(ReservationDto bookingRequest) {
        String flightCode = CommonUtil.safeTrim(bookingRequest.getFlightCode());
        if (!flightCode.isEmpty()) {
            return flightRepository.findByFlightCode(flightCode)
                    .orElseThrow(() -> new AirlineException(
                            ErrorCodeEnum.FLIGHT_NOT_FOUND,
                            "No flight found for code: " + flightCode));
        }

        String source = CommonUtil.safeTrim(bookingRequest.getSource());
        String destination = CommonUtil.safeTrim(bookingRequest.getDestination());
        List<FlightEntity> flights = flightRepository.findByRoute(source, destination);
        if (flights.isEmpty()) {
            throw new AirlineException(
                    ErrorCodeEnum.FLIGHT_NOT_FOUND,
                    "No flights found from " + source + " to " + destination);
        }
        return flights.get(0);
    }

    private String generateUniquePnr(BookingTokenPrototype tokenContext) {
        for (int attempt = 0; attempt < 5; attempt++) {
            String candidate = tokenContext.generatePnr();
            if (reservationRepository.findByPnr(candidate).isEmpty()) {
                return candidate;
            }
        }
        return tokenContext.generatePnr();
    }
}

package com.airline.management;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.airline.management.constant.ErrorCodeEnum;
import com.airline.management.dto.CancelDto;
import com.airline.management.dto.ReservationDto;
import com.airline.management.entity.FlightEntity;
import com.airline.management.entity.PassengerEntity;
import com.airline.management.entity.ReservationEntity;
import com.airline.management.exception.AirlineException;
import com.airline.management.repository.interfaces.CancelRepository;
import com.airline.management.repository.interfaces.FlightRepository;
import com.airline.management.repository.interfaces.PassengerRepository;
import com.airline.management.repository.interfaces.ReservationRepository;
import com.airline.management.service.helper.BookingLookupHelper;
import com.airline.management.service.helper.BookingTokenPrototype;
import com.airline.management.service.impl.BookingServiceImpl;
import com.airline.management.service.impl.CancellationServiceImpl;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;

class BookingAndCancellationUnitTest {

    private static ModelMapper createMapper() {
        ModelMapper mapper = new ModelMapper();
        mapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        return mapper;
    }

    @Test
    void bookFlightUsesLookupHelperAndMapsBookingDetails() {
        ReservationRepository reservationRepo = mock(ReservationRepository.class);
        PassengerRepository passengerRepo = mock(PassengerRepository.class);
        FlightRepository flightRepo = mock(FlightRepository.class);
        BookingLookupHelper lookupHelper = mock(BookingLookupHelper.class);

        PassengerEntity passenger = new PassengerEntity();
        passenger.setAadhar("435383928382");
        passenger.setName("Vinayak Koli");
        passenger.setNationality("India");

        FlightEntity flight = new FlightEntity();
        flight.setFlightCode("1003");
        flight.setFlightName("AI-1112");
        flight.setSource("Mumbai");
        flight.setDestination("Chennai");

        BookingTokenPrototype prototype = new BookingTokenPrototype();

        when(passengerRepo.findByAadhar("435383928382")).thenReturn(Optional.of(passenger));
        when(flightRepo.findByRoute("Mumbai", "Chennai")).thenReturn(List.of(flight));
        when(lookupHelper.acquireFreshTokenContext()).thenReturn(prototype);
        when(reservationRepo.findByPnr(any())).thenReturn(Optional.empty());

        BookingServiceImpl service = new BookingServiceImpl(
                reservationRepo, passengerRepo, flightRepo, lookupHelper, createMapper());

        ReservationDto request = new ReservationDto();
        request.setAadhar("435383928382");
        request.setSource("Mumbai");
        request.setDestination("Chennai");
        request.setTravelDate("2026-12-20");

        ReservationDto result = service.bookFlight(request);

        assertTrue(result.getPnr().startsWith("PNR-"));
        assertTrue(result.getTicket().startsWith("TIC-"));
        assertEquals("20-Dec-2026", result.getTravelDate());
        assertEquals("Vinayak Koli", result.getName());
        assertEquals("AI-1112", result.getFlightName());
        assertEquals(prototype.getPrototypeInstanceId(), result.getLookupPrototypeId());
        verify(reservationRepo).save(any(ReservationEntity.class));
    }

    @Test
    void bookFlightThrowsWhenCustomerMissing() {
        ReservationRepository reservationRepo = mock(ReservationRepository.class);
        PassengerRepository passengerRepo = mock(PassengerRepository.class);
        FlightRepository flightRepo = mock(FlightRepository.class);
        BookingLookupHelper lookupHelper = mock(BookingLookupHelper.class);

        when(passengerRepo.findByAadhar("000")).thenReturn(Optional.empty());

        BookingServiceImpl service = new BookingServiceImpl(
                reservationRepo, passengerRepo, flightRepo, lookupHelper, createMapper());

        ReservationDto request = new ReservationDto();
        request.setAadhar("000");

        AirlineException ex = assertThrows(AirlineException.class, () -> service.bookFlight(request));
        assertEquals(ErrorCodeEnum.CUSTOMER_NOT_FOUND, ex.getErrorCode());
    }

    @Test
    void cancelTicketSavesCancelRecordAndDeletesReservation() {
        ReservationRepository reservationRepo = mock(ReservationRepository.class);
        CancelRepository cancelRepo = mock(CancelRepository.class);
        BookingLookupHelper lookupHelper = mock(BookingLookupHelper.class);

        ReservationEntity reservation = new ReservationEntity();
        reservation.setPnr("PNR-123456");
        reservation.setName("Vinayak Koli");
        reservation.setFlightCode("1003");
        reservation.setTravelDate("01-Oct-2025");

        BookingTokenPrototype prototype = new BookingTokenPrototype();

        when(reservationRepo.findByPnr("PNR-123456")).thenReturn(Optional.of(reservation));
        when(lookupHelper.acquireFreshTokenContext()).thenReturn(prototype);

        CancellationServiceImpl service = new CancellationServiceImpl(
                reservationRepo, cancelRepo, lookupHelper, createMapper());

        CancelDto result = service.cancelTicket("PNR-123456");

        assertEquals("PNR-123456", result.getPnr());
        assertEquals("1003", result.getFlightCode());
        assertNotNull(result.getCancelNo());
        assertEquals(prototype.getPrototypeInstanceId(), result.getLookupPrototypeId());
        verify(cancelRepo).save(any());
        verify(reservationRepo).deleteByPnr("PNR-123456");
    }
}

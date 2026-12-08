package com.airline.management;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.airline.management.constant.Constant;
import com.airline.management.dto.DashboardSummaryDto;
import com.airline.management.dto.FlightDto;
import com.airline.management.dto.LookupResultDto;
import com.airline.management.exception.AirlineException;
import com.airline.management.service.factory.LookupFactory;
import com.airline.management.service.helper.BookingLookupHelper;
import com.airline.management.service.helper.BookingTokenPrototype;
import com.airline.management.service.interfaces.DashboardService;
import com.airline.management.service.interfaces.FlightService;
import com.airline.management.service.interfaces.LookupService;
import com.airline.management.service.interfaces.LookupStrategy;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AirlineContextAndLookupTest {

    @Autowired
    private BookingLookupHelper bookingLookupHelper;

    @Autowired
    private LookupFactory lookupFactory;

    @Autowired
    private LookupService lookupService;

    @Autowired
    private FlightService flightService;

    @Autowired
    private DashboardService dashboardService;

    @Test
    void atLookupReturnsFreshPrototypeInstanceEveryCall() {
        BookingTokenPrototype first = bookingLookupHelper.acquireFreshTokenContext();
        BookingTokenPrototype second = bookingLookupHelper.acquireFreshTokenContext();

        assertNotNull(first);
        assertNotNull(second);
        assertNotEquals(first.getPrototypeInstanceId(), second.getPrototypeInstanceId());
    }

    @Test
    void dependencyLookupFactoryResolvesStrategiesAndPrototypeProvider() {
        LookupStrategy flightStrategy = lookupFactory.resolveStrategy(Constant.LOOKUP_FLIGHT);
        LookupStrategy passengerStrategy = lookupFactory.resolveStrategy(Constant.LOOKUP_PASSENGER);

        assertEquals(Constant.LOOKUP_FLIGHT, flightStrategy.getLookupType());
        assertEquals(Constant.LOOKUP_PASSENGER, passengerStrategy.getLookupType());

        BookingTokenPrototype p1 = lookupFactory.lookupFreshTokenPrototype();
        BookingTokenPrototype p2 = lookupFactory.lookupFreshTokenPrototype();
        assertNotEquals(p1.getPrototypeInstanceId(), p2.getPrototypeInstanceId());

        assertThrows(AirlineException.class, () -> lookupFactory.resolveStrategy("UNKNOWN"));
    }

    @Test
    void readsExistingMySqlFlightsAndSummaryWithoutSchemaModification() {
        List<FlightDto> flights = flightService.getAllFlights();
        assertFalse(flights.isEmpty());

        DashboardSummaryDto summary = dashboardService.getSummary();
        assertEquals(flights.size(), summary.getTotalFlights());

        LookupResultDto lookup = lookupService.lookupRecord(Constant.LOOKUP_FLIGHT, flights.get(0).getFlightCode());
        assertNotNull(lookup.getRecord());
        assertNotNull(lookup.getPrototypeInstanceId());
    }
}

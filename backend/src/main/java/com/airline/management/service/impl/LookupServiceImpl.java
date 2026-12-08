package com.airline.management.service.impl;

import com.airline.management.dto.LookupResultDto;
import com.airline.management.service.factory.LookupFactory;
import com.airline.management.service.helper.BookingLookupHelper;
import com.airline.management.service.helper.BookingTokenPrototype;
import com.airline.management.service.interfaces.LookupService;
import com.airline.management.service.interfaces.LookupStrategy;
import org.springframework.stereotype.Service;

/**
 * Service implementation combining Dependency Lookup (ApplicationContext & ObjectProvider)
 * and Spring @Lookup Method Injection.
 */
@Service
public class LookupServiceImpl implements LookupService {

    private final LookupFactory lookupFactory;
    private final BookingLookupHelper bookingLookupHelper;

    public LookupServiceImpl(
            LookupFactory lookupFactory,
            BookingLookupHelper bookingLookupHelper) {
        this.lookupFactory = lookupFactory;
        this.bookingLookupHelper = bookingLookupHelper;
    }

    @Override
    public LookupResultDto lookupRecord(String type, String key) {
        LookupStrategy strategy = lookupFactory.resolveStrategy(type);
        Object record = strategy.lookupByKey(key);
        BookingTokenPrototype tokenContext = bookingLookupHelper.acquireFreshTokenContext();

        LookupResultDto result = new LookupResultDto();
        result.setLookupType(strategy.getLookupType());
        result.setSearchKey(key);
        result.setResolvedBeanName(strategy.getClass().getSimpleName());
        result.setLookupMechanism("ApplicationContext.getBean + @Lookup Prototype");
        result.setPrototypeInstanceId(tokenContext.getPrototypeInstanceId());
        result.setGeneratedAt(tokenContext.getGeneratedAt());
        result.setRecord(record);
        return result;
    }

    @Override
    public LookupResultDto inspectPrototypeLookup() {
        BookingTokenPrototype viaAnnotation = bookingLookupHelper.acquireFreshTokenContext();
        BookingTokenPrototype viaObjectProvider = lookupFactory.lookupFreshTokenPrototype();

        LookupResultDto result = new LookupResultDto();
        result.setLookupType("PROTOTYPE_PROBE");
        result.setSearchKey("@Lookup & ObjectProvider");
        result.setResolvedBeanName(BookingTokenPrototype.class.getSimpleName());
        result.setLookupMechanism(
                "@Lookup id=" + viaAnnotation.getPrototypeInstanceId()
                        + " | ObjectProvider id=" + viaObjectProvider.getPrototypeInstanceId());
        result.setPrototypeInstanceId(viaAnnotation.getPrototypeInstanceId());
        result.setGeneratedAt(viaAnnotation.getGeneratedAt());
        result.setRecord(java.util.Map.of(
                "atLookupInstanceId", viaAnnotation.getPrototypeInstanceId(),
                "atLookupSamplePnr", viaAnnotation.generatePnr(),
                "objectProviderInstanceId", viaObjectProvider.getPrototypeInstanceId(),
                "objectProviderSampleTicket", viaObjectProvider.generateTicketNumber()));
        return result;
    }
}

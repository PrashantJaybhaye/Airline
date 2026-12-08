package com.airline.management.service.helper;

import org.springframework.beans.factory.annotation.Lookup;
import org.springframework.stereotype.Component;

/**
 * Singleton helper demonstrating Spring Method Injection via @Lookup.
 * Spring overrides createBookingTokenPrototype() at runtime using CGLIB so each
 * invocation returns a brand-new prototype BookingTokenPrototype instance.
 */
@Component
public class BookingLookupHelper {

    @Lookup
    public BookingTokenPrototype createBookingTokenPrototype() {
        return null;
    }

    public BookingTokenPrototype acquireFreshTokenContext() {
        return createBookingTokenPrototype();
    }
}

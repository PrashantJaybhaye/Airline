package com.airline.management.constant;

/**
 * Application-wide static constants for API paths, prefixes, and formatting.
 */
public final class Constant {

    private Constant() {
    }

    public static final String API_BASE = "/api";

    public static final String PNR_PREFIX = "PNR-";
    public static final String TICKET_PREFIX = "TIC-";

    public static final int PNR_RANDOM_BOUND = 900000;
    public static final int PNR_RANDOM_OFFSET = 100000;

    public static final int TICKET_RANDOM_BOUND = 9000;
    public static final int TICKET_RANDOM_OFFSET = 1000;

    public static final int CANCEL_RANDOM_BOUND = 900000;
    public static final int CANCEL_RANDOM_OFFSET = 100000;

    public static final String DISPLAY_DATE_PATTERN = "dd-MMM-yyyy";

    public static final String LOOKUP_PASSENGER = "PASSENGER";
    public static final String LOOKUP_FLIGHT = "FLIGHT";
    public static final String LOOKUP_RESERVATION = "RESERVATION";
    public static final String LOOKUP_CANCELLATION = "CANCELLATION";
}

package com.airline.management.pojo.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Incoming API request POJO for adding a flight route.
 */
public class FlightRequestPojo {

    @NotBlank(message = "Flight code is required")
    @Size(max = 20, message = "Flight code must not exceed 20 characters")
    private String flightCode;

    @NotBlank(message = "Flight name is required")
    @Size(max = 15, message = "Flight name must not exceed 15 characters")
    private String flightName;

    @NotBlank(message = "Source city is required")
    @Size(max = 30, message = "Source must not exceed 30 characters")
    private String source;

    @NotBlank(message = "Destination city is required")
    @Size(max = 30, message = "Destination must not exceed 30 characters")
    private String destination;

    public String getFlightCode() {
        return flightCode;
    }

    public void setFlightCode(String flightCode) {
        this.flightCode = flightCode;
    }

    public String getFlightName() {
        return flightName;
    }

    public void setFlightName(String flightName) {
        this.flightName = flightName;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }
}

package com.airline.management.pojo.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Incoming API request POJO for booking a flight ticket.
 */
public class BookFlightRequestPojo {

    @NotBlank(message = "Aadhar number is required")
    @Size(max = 20, message = "Aadhar must not exceed 20 characters")
    private String aadhar;

    @NotBlank(message = "Source is required")
    @Size(max = 30, message = "Source must not exceed 30 characters")
    private String source;

    @NotBlank(message = "Destination is required")
    @Size(max = 30, message = "Destination must not exceed 30 characters")
    private String destination;

    @Size(max = 20, message = "Flight code must not exceed 20 characters")
    private String flightCode;

    @NotBlank(message = "Travel date is required")
    @Size(max = 30, message = "Travel date must not exceed 30 characters")
    private String travelDate;

    public String getAadhar() {
        return aadhar;
    }

    public void setAadhar(String aadhar) {
        this.aadhar = aadhar;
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

    public String getFlightCode() {
        return flightCode;
    }

    public void setFlightCode(String flightCode) {
        this.flightCode = flightCode;
    }

    public String getTravelDate() {
        return travelDate;
    }

    public void setTravelDate(String travelDate) {
        this.travelDate = travelDate;
    }
}

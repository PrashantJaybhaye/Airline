package com.airline.management.pojo.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Incoming API request POJO for cancelling a booked reservation.
 */
public class CancelTicketRequestPojo {

    @NotBlank(message = "PNR is required")
    @Size(max = 20, message = "PNR must not exceed 20 characters")
    private String pnr;

    public String getPnr() {
        return pnr;
    }

    public void setPnr(String pnr) {
        this.pnr = pnr;
    }
}

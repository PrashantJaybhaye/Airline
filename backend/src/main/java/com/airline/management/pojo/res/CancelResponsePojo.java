package com.airline.management.pojo.res;

/**
 * Outgoing API response POJO representing a ticket cancellation record.
 */
public class CancelResponsePojo {

    private String pnr;
    private String name;
    private String cancelNo;
    private String flightCode;
    private String travelDate;
    private String lookupPrototypeId;
    private String generatedAt;

    public String getPnr() {
        return pnr;
    }

    public void setPnr(String pnr) {
        this.pnr = pnr;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCancelNo() {
        return cancelNo;
    }

    public void setCancelNo(String cancelNo) {
        this.cancelNo = cancelNo;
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

    public String getLookupPrototypeId() {
        return lookupPrototypeId;
    }

    public void setLookupPrototypeId(String lookupPrototypeId) {
        this.lookupPrototypeId = lookupPrototypeId;
    }

    public String getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(String generatedAt) {
        this.generatedAt = generatedAt;
    }
}

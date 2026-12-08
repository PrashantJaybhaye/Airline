package com.airline.management.pojo.res;

import java.util.List;

/**
 * Outgoing API response POJO providing distinct source and destination options.
 */
public class FlightRoutesResponsePojo {

    private List<String> sources;
    private List<String> destinations;

    public FlightRoutesResponsePojo() {
    }

    public FlightRoutesResponsePojo(List<String> sources, List<String> destinations) {
        this.sources = sources;
        this.destinations = destinations;
    }

    public List<String> getSources() {
        return sources;
    }

    public void setSources(List<String> sources) {
        this.sources = sources;
    }

    public List<String> getDestinations() {
        return destinations;
    }

    public void setDestinations(List<String> destinations) {
        this.destinations = destinations;
    }
}

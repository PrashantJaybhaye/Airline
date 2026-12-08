package com.airline.management.service.interfaces;

import com.airline.management.dto.LookupResultDto;

/**
 * Service interface for unified record lookup and Spring @Lookup demonstration.
 */
public interface LookupService {

    LookupResultDto lookupRecord(String type, String key);

    LookupResultDto inspectPrototypeLookup();
}

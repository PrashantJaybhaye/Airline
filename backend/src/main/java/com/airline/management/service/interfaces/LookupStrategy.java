package com.airline.management.service.interfaces;

/**
 * Strategy interface for Spring Dependency Injection and container Lookup by record type.
 */
public interface LookupStrategy {

    String getLookupType();

    Object lookupByKey(String key);
}

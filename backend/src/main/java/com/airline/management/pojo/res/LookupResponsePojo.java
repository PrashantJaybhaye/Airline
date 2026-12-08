package com.airline.management.pojo.res;

/**
 * Outgoing API response POJO for Spring Dependency Lookup demonstrations.
 */
public class LookupResponsePojo {

    private String lookupType;
    private String searchKey;
    private String resolvedBeanName;
    private String lookupMechanism;
    private String prototypeInstanceId;
    private String generatedAt;
    private Object record;

    public String getLookupType() {
        return lookupType;
    }

    public void setLookupType(String lookupType) {
        this.lookupType = lookupType;
    }

    public String getSearchKey() {
        return searchKey;
    }

    public void setSearchKey(String searchKey) {
        this.searchKey = searchKey;
    }

    public String getResolvedBeanName() {
        return resolvedBeanName;
    }

    public void setResolvedBeanName(String resolvedBeanName) {
        this.resolvedBeanName = resolvedBeanName;
    }

    public String getLookupMechanism() {
        return lookupMechanism;
    }

    public void setLookupMechanism(String lookupMechanism) {
        this.lookupMechanism = lookupMechanism;
    }

    public String getPrototypeInstanceId() {
        return prototypeInstanceId;
    }

    public void setPrototypeInstanceId(String prototypeInstanceId) {
        this.prototypeInstanceId = prototypeInstanceId;
    }

    public String getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(String generatedAt) {
        this.generatedAt = generatedAt;
    }

    public Object getRecord() {
        return record;
    }

    public void setRecord(Object record) {
        this.record = record;
    }
}

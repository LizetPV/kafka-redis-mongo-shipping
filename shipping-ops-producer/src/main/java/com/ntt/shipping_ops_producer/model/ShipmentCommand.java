package com.ntt.shipping_ops_producer.model;

import jakarta.validation.constraints.NotBlank;

public class ShipmentCommand {
    @NotBlank private String shipmentId;
    @NotBlank private String orderId;
    @NotBlank private String customerId;
    @NotBlank private String address;
    @NotBlank private String city;
    @NotBlank private String postalCode;
    @NotBlank private String serviceLevel;


    private String correlationId;
    private Integer attemptNumber;
    /** Puede venir como ISO-8601 en el JSON; lo convertimos a epoch millis en el mapper/servicio */
    private String requestedAt;

    private String status;

    // getters/setters
    public String getShipmentId() { return shipmentId; }
    public void setShipmentId(String shipmentId) { this.shipmentId = shipmentId; }
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
    public String getServiceLevel() { return serviceLevel; }
    public void setServiceLevel(String serviceLevel) { this.serviceLevel = serviceLevel; }
    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
    public Integer getAttemptNumber() { return attemptNumber; }
    public void setAttemptNumber(Integer attemptNumber) { this.attemptNumber = attemptNumber; }
    public String getRequestedAt() { return requestedAt; }
    public void setRequestedAt(String requestedAt) { this.requestedAt = requestedAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

package rs.ac.ukg.fink.orders.model;

public enum ShipmentRequestStatus {
    CREATED,
    RESERVED,
    PAYMENT_PENDING,
    PAYMENT_CONFIRMED,
    PAYMENT_EXPIRED,
    CANCELLED,
    SHIPPED
}
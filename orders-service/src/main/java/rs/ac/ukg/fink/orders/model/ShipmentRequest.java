package rs.ac.ukg.fink.orders.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "shipment_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShipmentRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "shipment_request_id", nullable = false, unique = true, length = 100)
    private String shipmentRequestId;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "total_amount", nullable = false)
    private Integer totalAmount;

    @Column(name = "payment_deadline", nullable = false)
    private LocalDate paymentDeadline;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private ShipmentRequestStatus status = ShipmentRequestStatus.CREATED;

    @ElementCollection
    @CollectionTable(name = "shipment_request_items", joinColumns = @JoinColumn(name = "shipment_request_id"))
    @Builder.Default
    private List<ShipmentRequestItem> items = new ArrayList<>();

    public boolean isPaymentPending() {
        return this.status == ShipmentRequestStatus.PAYMENT_PENDING;
    }

    public boolean isPaymentExpired() {
        return this.status == ShipmentRequestStatus.PAYMENT_EXPIRED;
    }
}
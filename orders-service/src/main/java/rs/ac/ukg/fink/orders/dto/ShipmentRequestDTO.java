package rs.ac.ukg.fink.orders.dto;

import lombok.*;
import rs.ac.ukg.fink.orders.model.ShipmentRequestStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShipmentRequestDTO {
    private Long id;
    private String shipmentRequestId;
    private Long orderId;
    private Integer totalAmount;
    private LocalDate paymentDeadline;
    private ShipmentRequestStatus status;
    private List<ShipmentRequestItemDTO> items;
}
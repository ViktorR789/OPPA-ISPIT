package rs.ac.ukg.fink.billing.dto;

import lombok.*;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentRequest {
    private String shipmentRequestId;
    private LocalDate paymentDate;
}
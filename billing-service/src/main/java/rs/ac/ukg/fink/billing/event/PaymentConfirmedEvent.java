package rs.ac.ukg.fink.billing.event;

import lombok.*;
import java.io.Serializable;
import java.time.LocalDate;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentConfirmedEvent implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String shipmentRequestId;
    private LocalDate paymentDate;
    private long timestamp;
}
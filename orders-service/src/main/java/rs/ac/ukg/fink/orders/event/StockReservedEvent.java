package rs.ac.ukg.fink.orders.event;

import lombok.*;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockReservedEvent implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String shipmentRequestId;
    private boolean success;
    private String message;
    private long timestamp;
}
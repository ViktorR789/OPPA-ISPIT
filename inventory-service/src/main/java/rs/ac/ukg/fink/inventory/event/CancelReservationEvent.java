package rs.ac.ukg.fink.inventory.event;

import lombok.*;
import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CancelReservationEvent implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String shipmentRequestId;
    private List<CancelledItem> items;
    private String reason;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CancelledItem implements Serializable {
        private String itemCode;
        private Integer quantity;
        private String warehouseCode;
    }
}
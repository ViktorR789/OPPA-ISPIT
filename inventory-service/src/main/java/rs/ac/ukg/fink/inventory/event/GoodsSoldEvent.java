package rs.ac.ukg.fink.inventory.event;

import lombok.*;
import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GoodsSoldEvent implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String shipmentRequestId;
    private String invoiceId;
    private List<SoldItem> items;
    private long timestamp;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SoldItem implements Serializable {
        private String itemCode;
        private Integer quantity;
        private String unitOfMeasure;
    }
}
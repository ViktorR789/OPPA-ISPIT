package rs.ac.ukg.fink.inventory.event;

import lombok.*;
import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReserveStockCommand implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String shipmentRequestId;
    private List<StockItem> items;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StockItem implements Serializable {
        private String itemCode;
        private Integer quantity;
        private String unitOfMeasure;
        private Integer offeredPrice;
    }
}
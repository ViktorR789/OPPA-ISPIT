package rs.ac.ukg.fink.inventory.event;

import lombok.*;
import java.io.Serializable;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockReplenishedEvent implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private LocalDate date;
    private String supplierCode;
    private String warehouseCode;
    private String itemCode;
    private Integer quantity;
    private String unitOfMeasure;
    private Integer purchasePrice;
    private long timestamp;
}
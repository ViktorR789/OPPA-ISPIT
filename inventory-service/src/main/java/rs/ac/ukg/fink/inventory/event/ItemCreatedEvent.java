package rs.ac.ukg.fink.inventory.event;

import lombok.*;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemCreatedEvent implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String itemCode;
    private String name;
    private String unitOfMeasure;
    private boolean active;
    private Integer purchasePrice;
    private long timestamp;
}
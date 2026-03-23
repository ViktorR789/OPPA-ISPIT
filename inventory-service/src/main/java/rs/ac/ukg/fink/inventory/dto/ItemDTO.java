package rs.ac.ukg.fink.inventory.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemDTO {
    private String itemCode;
    private String name;
    private String unitOfMeasure;
    private boolean active;
    private Integer purchasePrice;
}
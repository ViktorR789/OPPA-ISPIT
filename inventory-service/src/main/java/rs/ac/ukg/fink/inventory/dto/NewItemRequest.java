package rs.ac.ukg.fink.inventory.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NewItemRequest {
    private String itemCode;
    private String name;
    private String unitOfMeasure;
    private Integer purchasePrice;
}
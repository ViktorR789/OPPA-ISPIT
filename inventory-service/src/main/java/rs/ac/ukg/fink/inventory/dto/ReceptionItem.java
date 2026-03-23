package rs.ac.ukg.fink.inventory.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReceptionItem {
    private String itemCode;
    private Integer quantity;
    private String unitOfMeasure;
    private Integer purchasePrice;
}
package rs.ac.ukg.fink.orders.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShipmentRequestItemDTO {
    private String itemCode;
    private String itemName;
    private Integer quantity;
    private String unitOfMeasure;
    private Integer sellingPrice;
    private Integer totalPrice;
}
package rs.ac.ukg.fink.orders.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItemRequestDTO {
    private String itemCode;
    private String itemName;
    private Integer requestedQuantity;
    private String unitOfMeasure;
    private Integer sellingPrice;
}
package rs.ac.ukg.fink.orders.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItemResponse {
    private Long id;
    private String itemCode;
    private String itemName;
    private Integer requestedQuantity;
    private String unitOfMeasure;
    private Integer sellingPrice;
    private Integer totalPrice;
}
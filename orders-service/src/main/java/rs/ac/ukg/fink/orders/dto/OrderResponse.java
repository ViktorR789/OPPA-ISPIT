package rs.ac.ukg.fink.orders.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {
    private Long id;
    private LocalDate orderDate;
    private String customerCode;
    private String customerName;
    private String deliveryAddress;
    private List<OrderItemResponse> items;
    private Integer totalAmount;
}
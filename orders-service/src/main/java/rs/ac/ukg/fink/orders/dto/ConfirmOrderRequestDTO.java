package rs.ac.ukg.fink.orders.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConfirmOrderRequestDTO {
    private Long orderId;
}
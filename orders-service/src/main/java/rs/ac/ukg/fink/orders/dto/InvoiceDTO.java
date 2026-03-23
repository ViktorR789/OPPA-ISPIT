package rs.ac.ukg.fink.orders.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvoiceDTO {
    private Long id;
    private String invoiceId;
    private String shipmentRequestId;
    private LocalDate paymentDate;
    private Integer totalAmount;
    private List<InvoiceItemDTO> items;
}
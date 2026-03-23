package rs.ac.ukg.fink.inventory.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReceptionRequestDTO {
    private LocalDate date;
    private String supplierCode;
    private String warehouseCode;
    private List<ReceptionItem> items;
}
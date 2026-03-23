package rs.ac.ukg.fink.orders.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShipmentRequestItem {

    @Column(name = "item_code", length = 50)
    private String itemCode;

    @Column(name = "item_name", length = 200)
    private String itemName;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "unit_of_measure", length = 50)
    private String unitOfMeasure;

    @Column(name = "selling_price")
    private Integer sellingPrice;

    public Integer getTotalPrice() {
        return this.quantity * this.sellingPrice;
    }
}
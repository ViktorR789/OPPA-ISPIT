package rs.ac.ukg.fink.orders.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "product_pricing")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductPricing {

    @Id
    @Column(name = "item_code", length = 50)
    private String itemCode;

    @Column(name = "item_name", length = 200)
    private String itemName;

    @Column(name = "unit_of_measure", length = 50)
    private String unitOfMeasure;

    @Column(name = "purchase_price")
    private Integer purchasePrice;  

    @Column(name = "selling_price")
    private Integer sellingPrice;  

    @Column(name = "margin_percentage")
    @Builder.Default
    private Integer marginPercentage = 15;  

    @Column(name = "last_updated")
    private Long lastUpdated;

    public void calculateSellingPrice() {
        if (this.purchasePrice != null) {
            this.sellingPrice = (int) Math.round(
                this.purchasePrice * (1 + this.marginPercentage / 100.0)
            );
            this.lastUpdated = System.currentTimeMillis();
        }
    }
}
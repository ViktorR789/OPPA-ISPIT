package rs.ac.ukg.fink.inventory.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="inventory_states",uniqueConstraints=@UniqueConstraint(columnNames= {"warehouse_core","item_code"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryState{
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="id")
	private long id;
	
	@Column(name="warehouse_code",nullable=false,length=50)
	private String warehouseCode;
	
	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="item_code",nullable=false,foreignKey=@ForeignKey(name="fk_inventory_item"))
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Item item;
	
	@Column(name="total_quantity",nullable=false)
	@Builder.Default
	private Integer totalQuantity=0;
	
	@Column(name="reserved_quantity",nullable=false)
	@Builder.Default
	private Integer reservedQuantity=0;
	
	@Transient
	public Integer getAvailableQuantity() {
		return this.totalQuantity-this.reservedQuantity;
	}
	
	public void addStock(Integer quantity) {
		this.totalQuantity+=quantity;
	}
	
	public boolean tryReserveStock(Integer quantity) {
		if(getAvailableQuantity()>quantity) {
			this.reservedQuantity+=quantity;
			return true;
		}
		return false;
	}
	
	public void releaseReservation(Integer quantity) {
		this.reservedQuantity=Math.max(0, this.reservedQuantity-quantity);
	}
	
	public void deductStock(Integer quantity) {
		this.totalQuantity=Math.max(0, this.totalQuantity-quantity);
		this.reservedQuantity=Math.max(0, this.reservedQuantity-quantity);
	}
	
}
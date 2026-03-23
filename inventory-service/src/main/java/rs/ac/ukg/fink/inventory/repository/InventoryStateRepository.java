package rs.ac.ukg.fink.inventory.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import rs.ac.ukg.fink.inventory.model.InventoryState;
import rs.ac.ukg.fink.inventory.model.Item;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryStateRepository extends JpaRepository<InventoryState, Long> {

    List<InventoryState> findByItem_ItemCode(String itemCode);

    Optional<InventoryState> findByWarehouseCodeAndItem_ItemCode(String warehouseCode, String itemCode);

    List<InventoryState> findByWarehouseCode(String warehouseCode);

    boolean existsByWarehouseCodeAndItem_ItemCode(String warehouseCode, String itemCode);
}
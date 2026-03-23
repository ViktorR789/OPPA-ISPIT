package rs.ac.ukg.fink.inventory.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rs.ac.ukg.fink.inventory.model.Item;

import java.util.Optional;

@Repository
public interface ItemRepository extends JpaRepository<Item, String> {
    Optional<Item> findByItemCode(String itemCode);
    
    boolean existsByItemCode(String itemCode);
}
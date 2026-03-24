package rs.ac.ukg.fink.orders.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rs.ac.ukg.fink.orders.model.ProductPricing;

@Repository
public interface ProductPricingRepository extends JpaRepository<ProductPricing, String> {
    
}
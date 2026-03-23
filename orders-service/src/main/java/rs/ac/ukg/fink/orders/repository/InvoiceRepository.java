package rs.ac.ukg.fink.orders.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rs.ac.ukg.fink.orders.model.Invoice;

import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findByInvoiceId(String invoiceId);

    Optional<Invoice> findByShipmentRequestId(String shipmentRequestId);

    boolean existsByShipmentRequestId(String shipmentRequestId);
}
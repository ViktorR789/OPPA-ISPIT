package rs.ac.ukg.fink.orders.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import rs.ac.ukg.fink.orders.model.ShipmentRequest;
import rs.ac.ukg.fink.orders.model.ShipmentRequestStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShipmentRequestRepository extends JpaRepository<ShipmentRequest, Long> {

    Optional<ShipmentRequest> findByShipmentRequestId(String shipmentRequestId);

    List<ShipmentRequest> findByStatus(ShipmentRequestStatus status);

    @Query("SELECT sr FROM ShipmentRequest sr WHERE sr.status = :status AND sr.paymentDeadline < :today")
    List<ShipmentRequest> findExpiredByStatus(@Param("status") ShipmentRequestStatus status, @Param("today") LocalDate today);
    

    boolean existsByOrderId(Long orderId);
}
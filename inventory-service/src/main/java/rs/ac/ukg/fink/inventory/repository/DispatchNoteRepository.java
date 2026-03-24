package rs.ac.ukg.fink.inventory.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rs.ac.ukg.fink.inventory.model.DispatchNote;

import java.util.List;

@Repository
public interface DispatchNoteRepository extends JpaRepository<DispatchNote, Long> {
    List<DispatchNote> findByShipmentRequestId(String shipmentRequestId);
}
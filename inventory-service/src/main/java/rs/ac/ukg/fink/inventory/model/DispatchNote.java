package rs.ac.ukg.fink.inventory.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "dispatch_notes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DispatchNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "dispatch_note_id", nullable = false, unique = true, length = 100)
    private String dispatchNoteId;

    @Column(name = "shipment_request_id", nullable = false, length = 100)
    private String shipmentRequestId;

    @Column(name = "dispatch_date", nullable = false)
    private LocalDate dispatchDate;

    @OneToMany(mappedBy = "dispatchNote", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DispatchNoteItem> items = new ArrayList<>();

    public void addItem(DispatchNoteItem item) {
        items.add(item);
        item.setDispatchNote(this);
    }
}
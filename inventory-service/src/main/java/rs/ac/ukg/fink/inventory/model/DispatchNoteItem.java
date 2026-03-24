package rs.ac.ukg.fink.inventory.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "dispatch_note_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DispatchNoteItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dispatch_note_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private DispatchNote dispatchNote;

    @Column(name = "item_code", nullable = false, length = 50)
    private String itemCode;

    @Column(name = "item_name", nullable = false, length = 200)
    private String itemName;
    

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "unit_of_measure", nullable = false, length = 50)
    private String unitOfMeasure;
}
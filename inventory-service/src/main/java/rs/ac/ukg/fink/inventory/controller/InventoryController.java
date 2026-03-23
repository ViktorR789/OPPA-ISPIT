package rs.ac.ukg.fink.inventory.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rs.ac.ukg.fink.inventory.dto.ItemDTO;
import rs.ac.ukg.fink.inventory.dto.NewItemRequest;
import rs.ac.ukg.fink.inventory.dto.ReceptionRequestDTO;
import rs.ac.ukg.fink.inventory.dto.StockDTO;
import rs.ac.ukg.fink.inventory.model.Item;
import rs.ac.ukg.fink.inventory.model.InventoryState;
import rs.ac.ukg.fink.inventory.service.InventoryService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/items")
    public ResponseEntity<List<ItemDTO>> getAllItems() {
        List<Item> items = inventoryService.getAllItems();
        List<ItemDTO> itemDTOs = items.stream()
            .map(item -> ItemDTO.builder()
                .itemCode(item.getItemCode())
                .name(item.getName())
                .unitOfMeasure(item.getUnitOfMeasure())
                .active(item.isActive())
                .purchasePrice(item.getPurchasePrice())
                .build())
            .collect(Collectors.toList());
        return ResponseEntity.ok(itemDTOs);
    }

    @GetMapping("/items/{itemCode}/state")
    public ResponseEntity<List<StockDTO>> getItemState(@PathVariable String itemCode) {
        List<InventoryState> states = inventoryService.getItemState(itemCode);
        List<StockDTO> stockDTOs = states.stream()
            .map(state -> StockDTO.builder()
                .warehouseCode(state.getWarehouseCode())
                .itemCode(state.getItem().getItemCode())
                .totalQuantity(state.getTotalQuantity())
                .reservedQuantity(state.getReservedQuantity())
                .availableQuantity(state.getAvailableQuantity())
                .purchasePrice(state.getItem().getPurchasePrice())
                .build())
            .collect(Collectors.toList());
        return ResponseEntity.ok(stockDTOs);
    }

    @PostMapping("/items")
    public ResponseEntity<ItemDTO> newItem(@RequestBody NewItemRequest request) {
        Item item = inventoryService.newItem(request);
        ItemDTO itemDTO = ItemDTO.builder()
            .itemCode(item.getItemCode())
            .name(item.getName())
            .unitOfMeasure(item.getUnitOfMeasure())
            .active(item.isActive())
            .purchasePrice(item.getPurchasePrice())
            .build();
        return ResponseEntity.ok(itemDTO);
    }

    @PostMapping("/reception-of-goods")
    public ResponseEntity<Void> receptionOfGoods(@RequestBody ReceptionRequestDTO request) {
        inventoryService.receptionOfGoods(request);
        return ResponseEntity.ok().build();
    }
}
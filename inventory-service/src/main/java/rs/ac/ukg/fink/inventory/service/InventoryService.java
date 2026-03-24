package rs.ac.ukg.fink.inventory.service;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.ukg.fink.inventory.config.RabbitMQConfig;
import rs.ac.ukg.fink.inventory.dto.NewItemRequest;
import rs.ac.ukg.fink.inventory.dto.ReceptionItem;
import rs.ac.ukg.fink.inventory.dto.ReceptionRequestDTO;
import rs.ac.ukg.fink.inventory.event.*;
import rs.ac.ukg.fink.inventory.model.Item;
import rs.ac.ukg.fink.inventory.model.InventoryState;
import rs.ac.ukg.fink.inventory.model.DispatchNote;
import rs.ac.ukg.fink.inventory.model.DispatchNoteItem;
import rs.ac.ukg.fink.inventory.repository.InventoryStateRepository;
import rs.ac.ukg.fink.inventory.repository.ItemRepository;
import rs.ac.ukg.fink.inventory.repository.DispatchNoteRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final ItemRepository itemRepository;
    private final InventoryStateRepository inventoryStateRepository;
    private final DispatchNoteRepository dispatchNoteRepository;
    private final RabbitTemplate rabbitTemplate;

    public List<Item> getAllItems() {
        return itemRepository.findAll();
    }

    public List<InventoryState> getItemState(String itemCode) {
        return inventoryStateRepository.findByItem_ItemCode(itemCode);
    }

    @Transactional
    public Item newItem(NewItemRequest request) {
        if (itemRepository.existsByItemCode(request.getItemCode())) {
            throw new RuntimeException("Item with code " + request.getItemCode() + " already exists");
        }

        Item item = Item.builder()
            .itemCode(request.getItemCode())
            .name(request.getName())
            .unitOfMeasure(request.getUnitOfMeasure())
            .active(true)
            .purchasePrice(request.getPurchasePrice()) 
            .build();

        Item savedItem = itemRepository.save(item);

        ItemCreatedEvent event = ItemCreatedEvent.builder()
            .itemCode(savedItem.getItemCode())
            .name(savedItem.getName())
            .unitOfMeasure(savedItem.getUnitOfMeasure())
            .active(savedItem.isActive())
            .purchasePrice(savedItem.getPurchasePrice())
            .timestamp(System.currentTimeMillis())
            .build();

        rabbitTemplate.convertAndSend(
            RabbitMQConfig.INVENTORY_EXCHANGE,
            RabbitMQConfig.ITEM_CREATED_KEY,
            event
        );

        return savedItem;
    }

    @Transactional
    public void receptionOfGoods(ReceptionRequestDTO request) {
        for (ReceptionItem receptionItem : request.getItems()) {
            Item item = itemRepository.findByItemCode(receptionItem.getItemCode()).orElse(null);
            if(item==null) {
            	throw new RuntimeException("Itemnot found: "+receptionItem.getItemCode());
            }

            if (!item.isActive()) {
                throw new RuntimeException("Item is not active: " + receptionItem.getItemCode());
            }

            InventoryState inventoryState = inventoryStateRepository
                .findByWarehouseCodeAndItem_ItemCode(request.getWarehouseCode(), receptionItem.getItemCode())
                .orElse(null);
            
            if(inventoryState==null) {
            	inventoryState=InventoryState.builder()
            			.warehouseCode(request.getWarehouseCode())
            			.item(item)
            			.totalQuantity(0)
            			.reservedQuantity(0)
            			.build();
            	inventoryState=inventoryStateRepository.save(inventoryState);
            }

            inventoryState.addStock(receptionItem.getQuantity());
            inventoryStateRepository.save(inventoryState);

            StockReplenishedEvent event = StockReplenishedEvent.builder()
                .date(request.getDate())
                .supplierCode(request.getSupplierCode())
                .warehouseCode(request.getWarehouseCode())
                .itemCode(receptionItem.getItemCode())
                .quantity(receptionItem.getQuantity())
                .unitOfMeasure(receptionItem.getUnitOfMeasure())
                .purchasePrice(receptionItem.getPurchasePrice())
                .timestamp(System.currentTimeMillis())
                .build();

            rabbitTemplate.convertAndSend(
                RabbitMQConfig.INVENTORY_EXCHANGE,
                RabbitMQConfig.STOCK_REPLENISHED_KEY,
                event
            );
        }
    }

    @Transactional
    public void reserveStock(ReserveStockCommand command) {
        boolean allReserved = true;
        String failedItemCode = null;
        String failureReason = null;

        for (ReserveStockCommand.StockItem stockItem : command.getItems()) {
            List<InventoryState> states = inventoryStateRepository.findByItem_ItemCode(stockItem.getItemCode());

            if (states.isEmpty()) {
                allReserved = false;
                failedItemCode = stockItem.getItemCode();
                failureReason = "No stock records found for item";
                break;
            }

            Integer remainingToReserve = stockItem.getQuantity();
            List<InventoryState> statesToReserveFrom = new ArrayList<>();
            List<Integer> reservedQuantities = new ArrayList<>(); 

            for (InventoryState state : states) {
                if (remainingToReserve <= 0) break;

                Integer available = state.getAvailableQuantity();
                if (available > 0) {
                    Integer toReserve = Math.min(available, remainingToReserve);
                    state.tryReserveStock(toReserve);
                    statesToReserveFrom.add(state);
                    reservedQuantities.add(toReserve); 
                    remainingToReserve -= toReserve;  
                }
            }

            if (remainingToReserve > 0) {
                allReserved = false;
                failedItemCode = stockItem.getItemCode();
                failureReason = "Insufficient stock across warehouses";

                for (int i = 0; i < statesToReserveFrom.size(); i++) {
                    InventoryState state = statesToReserveFrom.get(i);
                    Integer quantityToRelease = reservedQuantities.get(i);
                    state.releaseReservation(quantityToRelease);
                    inventoryStateRepository.save(state);
                }
                break;
            }

            inventoryStateRepository.saveAll(statesToReserveFrom);
        }

        if (allReserved) {
            StockReservedEvent event = StockReservedEvent.builder()
                .shipmentRequestId(command.getShipmentRequestId())
                .success(true)
                .message("Stock reserved successfully")
                .timestamp(System.currentTimeMillis())
                .build();

            rabbitTemplate.convertAndSend(
                RabbitMQConfig.INVENTORY_EXCHANGE,
                RabbitMQConfig.STOCK_RESERVED_KEY,
                event
            );
        } else {
            StockReservationFailedEvent event = StockReservationFailedEvent.builder()
                .shipmentRequestId(command.getShipmentRequestId())
                .itemCode(failedItemCode)
                .reason(failureReason)  
                .timestamp(System.currentTimeMillis())
                .build();

            rabbitTemplate.convertAndSend(
                RabbitMQConfig.INVENTORY_EXCHANGE,
                RabbitMQConfig.STOCK_RESERVATION_FAILED_KEY,
                event
            );
        }
    }

    @Transactional
    public void cancelReservation(CancelReservationEvent event) {
        for (CancelReservationEvent.CancelledItem cancelledItem : event.getItems()) {
            InventoryState state=inventoryStateRepository
            		.findByWarehouseCodeAndItem_ItemCode(cancelledItem.getWarehouseCode(), cancelledItem.getItemCode()).orElse(null);
            
            if(state!=null) {
            	state.releaseReservation(cancelledItem.getQuantity());
            	inventoryStateRepository.save(state);
            }
            
        }
    }

    @Transactional
    public void processGoodsSold(GoodsSoldEvent event) {
        for (GoodsSoldEvent.SoldItem soldItem : event.getItems()) {
            List<InventoryState> states = inventoryStateRepository.findByItem_ItemCode(soldItem.getItemCode());
            
            Integer remainingToDeduct = soldItem.getQuantity();
            
            DispatchNote dispatchNote = DispatchNote.builder()
                    .dispatchNoteId("DN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                    .shipmentRequestId(event.getShipmentRequestId())
                    .dispatchDate(LocalDate.now())
                    .items(new ArrayList<>())
                    .build();
            
            for (InventoryState state : states) {
                if (remainingToDeduct <= 0) break;
		
                Integer reserved = state.getReservedQuantity();
                if (reserved > 0) {
                    Integer toDeduct = Math.min(reserved, remainingToDeduct);
                    state.deductStock(toDeduct);
                    inventoryStateRepository.save(state);
                    remainingToDeduct -= toDeduct;
                    DispatchNoteItem noteItem=DispatchNoteItem.builder()
                    		.itemCode(state.getItem().getItemCode())
                    		.itemName(state.getItem().getName())
                    		.quantity(toDeduct)
                    		.unitOfMeasure(state.getItem().getUnitOfMeasure())
                    		.build();
                    dispatchNote.addItem(noteItem);
                }
            }
            dispatchNoteRepository.save(dispatchNote);
        }
    }
}
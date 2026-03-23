package rs.ac.ukg.fink.inventory.listener;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import rs.ac.ukg.fink.inventory.config.RabbitMQConfig;
import rs.ac.ukg.fink.inventory.event.CancelReservationEvent;
import rs.ac.ukg.fink.inventory.event.GoodsSoldEvent;
import rs.ac.ukg.fink.inventory.event.ReserveStockCommand;
import rs.ac.ukg.fink.inventory.service.InventoryService;

@Component
@RequiredArgsConstructor
public class InventoryEventListener {

    private final InventoryService inventoryService;

    @RabbitListener(queues = RabbitMQConfig.RESERVE_STOCK_QUEUE)
    public void handleReserveStock(ReserveStockCommand command) {
        inventoryService.reserveStock(command);
    }

    @RabbitListener(queues = RabbitMQConfig.CANCEL_RESERVATION_QUEUE)
    public void handleCancelReservation(CancelReservationEvent event) {
        inventoryService.cancelReservation(event);
    }

    @RabbitListener(queues = RabbitMQConfig.GOODS_SOLD_QUEUE)
    public void handleGoodsSold(GoodsSoldEvent event) {
        inventoryService.processGoodsSold(event);
    }
}
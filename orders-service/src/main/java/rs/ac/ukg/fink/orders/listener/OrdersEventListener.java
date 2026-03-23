package rs.ac.ukg.fink.orders.listener;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import rs.ac.ukg.fink.orders.config.RabbitMQConfig;
import rs.ac.ukg.fink.orders.event.*;
import rs.ac.ukg.fink.orders.service.OrdersService;

@Component
@RequiredArgsConstructor
public class OrdersEventListener {

    private final OrdersService ordersService;
    
    @RabbitListener(queues = RabbitMQConfig.ITEM_CREATED_QUEUE)
    public void handleItemCreated(ItemCreatedEvent event) {
        ordersService.handleItemCreated(event);
    }

    @RabbitListener(queues = RabbitMQConfig.STOCK_REPLENISHED_QUEUE)
    public void handleStockReplenished(StockReplenishedEvent event) {
        ordersService.handleStockReplenished(event);
    }

    @RabbitListener(queues = RabbitMQConfig.STOCK_RESERVATION_FAILED_QUEUE)
    public void handleStockReservationFailed(StockReservationFailedEvent event) {
        ordersService.handleStockReservationFailed(event);
    }
    
    @RabbitListener(queues = RabbitMQConfig.STOCK_RESERVED_QUEUE)
    public void handleStockReserved(StockReservedEvent event) {
        System.out.println(" RECEIVED StockReservedEvent: " + event.getShipmentRequestId());
        ordersService.handleStockReserved(event);
    }

    @RabbitListener(queues = RabbitMQConfig.PAYMENT_CONFIRMED_QUEUE)
    public void handlePaymentConfirmed(PaymentConfirmedEvent event) {
        try {
            ordersService.handlePaymentConfirmed(event);
            System.out.println(" handlePaymentConfirmed completed");
        } catch (Exception e) {
            System.err.println(" ERROR in handlePaymentConfirmed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    
}
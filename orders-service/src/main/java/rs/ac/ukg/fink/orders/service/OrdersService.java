package rs.ac.ukg.fink.orders.service;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.ukg.fink.orders.config.RabbitMQConfig;
import rs.ac.ukg.fink.orders.dto.*;
import rs.ac.ukg.fink.orders.event.*;
import rs.ac.ukg.fink.orders.model.*;
import rs.ac.ukg.fink.orders.repository.InvoiceRepository;
import rs.ac.ukg.fink.orders.repository.OrderRepository;
import rs.ac.ukg.fink.orders.repository.ShipmentRequestRepository;
import rs.ac.ukg.fink.orders.repository.ProductPricingRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrdersService {

    private final OrderRepository orderRepository;
    private final ShipmentRequestRepository shipmentRequestRepository;
    private final InvoiceRepository invoiceRepository;
    private final ProductPricingRepository productPricingRepository;
    private final RabbitTemplate rabbitTemplate;

    public List<OrderResponse> getAllOrders() {
        List<Order> orders = orderRepository.findAll();
        List<OrderResponse> responses = new ArrayList<>();
        for (Order order : orders) {
            responses.add(convertToOrderResponse(order));
        }
        return responses;
    }

    public OrderResponse getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            throw new RuntimeException("Order not found with id: " + orderId);
        }
        return convertToOrderResponse(order);
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequestDTO request) {
        Order order = Order.builder()
            .orderDate(request.getOrderDate() != null ? request.getOrderDate() : LocalDate.now())
            .customerCode(request.getCustomerCode())
            .customerName(request.getCustomerName())
            .deliveryAddress(request.getDeliveryAddress())
            .items(new ArrayList<>())
            .build();

        if (request.getItems() != null) {
            for (OrderItemRequestDTO itemRequest : request.getItems()) {
                ProductPricing pricing = productPricingRepository.findById(itemRequest.getItemCode())
                    .orElseThrow(() -> new RuntimeException(
                        "Pricing not found for item: " + itemRequest.getItemCode()
                    ));
                
                if(!itemRequest.getUnitOfMeasure().equals(pricing.getUnitOfMeasure())) {
                	throw new RuntimeException("Unit of measure do not match.");
                }
                
                /*if(itemRequest.getSellingPrice()<pricing.getSellingPrice()) {
                	throw new RuntimeException("Offered price is lower than selling price.");
                }*/
                
                OrderItem item = OrderItem.builder()
                    .itemCode(itemRequest.getItemCode())
                    .itemName(pricing.getItemName())  
                    .requestedQuantity(itemRequest.getRequestedQuantity())
                    .unitOfMeasure(pricing.getUnitOfMeasure())  
                    .sellingPrice(pricing.getSellingPrice())  
                    .build();
                order.addItem(item);
            }
        }

        Order savedOrder = orderRepository.save(order);
        return convertToOrderResponse(savedOrder);
    }

    @Transactional
    public ShipmentRequestDTO confirmOrder(ConfirmOrderRequestDTO request) {
    	Order order = orderRepository.findByIdWithItems(request.getOrderId()).orElse(null);
        
        if (order == null) {
            throw new RuntimeException("Order not found with id: " + request.getOrderId());
        }

        if (shipmentRequestRepository.existsByOrderId(order.getId())) {
            throw new RuntimeException("ShipmentRequest already exists for order: " + order.getId());
        }

        Integer totalAmount = 0;
        List<ShipmentRequestItem> items = new ArrayList<>();

        for (OrderItem orderItem : order.getItems()) { 
            ShipmentRequestItem shipmentItem = ShipmentRequestItem.builder()
                .itemCode(orderItem.getItemCode())
                .itemName(orderItem.getItemName())
                .quantity(orderItem.getRequestedQuantity())
                .unitOfMeasure(orderItem.getUnitOfMeasure())
                .sellingPrice(orderItem.getSellingPrice())
                .build();
            items.add(shipmentItem);
            totalAmount += shipmentItem.getTotalPrice();
        }

        ShipmentRequest shipmentRequest = ShipmentRequest.builder()
            .shipmentRequestId(UUID.randomUUID().toString())
            .orderId(order.getId())
            .totalAmount(totalAmount)
            .paymentDeadline(LocalDate.now().plusDays(3))
            .status(ShipmentRequestStatus.CREATED)
            .items(items)
            .build();
        

        shipmentRequest = shipmentRequestRepository.save(shipmentRequest);

        List<ReserveStockCommand.StockItem> stockItems = new ArrayList<>();
        for (ShipmentRequestItem item : items) {
            ReserveStockCommand.StockItem stockItem = ReserveStockCommand.StockItem.builder()
                .itemCode(item.getItemCode())
                .quantity(item.getQuantity())
                .unitOfMeasure(item.getUnitOfMeasure())
                .offeredPrice(item.getSellingPrice())
                .build();
            stockItems.add(stockItem);
        }

        ReserveStockCommand command = ReserveStockCommand.builder()
            .shipmentRequestId(shipmentRequest.getShipmentRequestId())
            .items(stockItems)
            .build();

        rabbitTemplate.convertAndSend(
            RabbitMQConfig.INVENTORY_COMMAND_EXCHANGE,
            RabbitMQConfig.RESERVE_STOCK_KEY,
            command
        );

        return convertToShipmentRequestDTO(shipmentRequest);
    }

    @Transactional
    public void handleStockReserved(StockReservedEvent event) {
        ShipmentRequest shipmentRequest = shipmentRequestRepository.findByShipmentRequestId(event.getShipmentRequestId()).orElse(null);
        if (shipmentRequest == null) {
            return;
        }

        shipmentRequest.setStatus(ShipmentRequestStatus.PAYMENT_PENDING);
        shipmentRequestRepository.save(shipmentRequest);
    }

    @Transactional
    public void handleStockReservationFailed(StockReservationFailedEvent event) {
        ShipmentRequest shipmentRequest = shipmentRequestRepository.findByShipmentRequestId(event.getShipmentRequestId()).orElse(null);
        if (shipmentRequest == null) {
            return;
        }

        shipmentRequest.setStatus(ShipmentRequestStatus.CANCELLED);
        shipmentRequestRepository.save(shipmentRequest);
    }

    @Transactional
    public void handlePaymentConfirmed(PaymentConfirmedEvent event) {
        
        ShipmentRequest shipmentRequest = shipmentRequestRepository
            .findByShipmentRequestId(event.getShipmentRequestId())
            .orElse(null);
        
        if (shipmentRequest == null) {
        	throw new RuntimeException("ShipmentRequest not found: " + event.getShipmentRequestId());
        }
        
        if (shipmentRequest.getStatus() != ShipmentRequestStatus.PAYMENT_PENDING) {
            throw new RuntimeException("Invalid status for payment: " + shipmentRequest.getStatus());
        }
        
        shipmentRequest.setStatus(ShipmentRequestStatus.PAYMENT_CONFIRMED);
        shipmentRequestRepository.save(shipmentRequest);
        
        if (invoiceRepository.existsByShipmentRequestId(shipmentRequest.getShipmentRequestId())) {
            System.out.println("Invoice already exists!");
            return;
        }
        
        System.out.println("Creating Invoice");
        
       
        List<InvoiceItem> invoiceItems = new ArrayList<>();
        for (ShipmentRequestItem item : shipmentRequest.getItems()) {
            InvoiceItem invoiceItem = InvoiceItem.builder()
                .itemCode(item.getItemCode())
                .itemName(item.getItemName())
                .quantity(item.getQuantity())
                .unitOfMeasure(item.getUnitOfMeasure())
                .sellingPrice(item.getSellingPrice())
                .build();
            invoiceItems.add(invoiceItem);
            
        }
        
        Invoice invoice = Invoice.builder()
            .invoiceId("INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
            .shipmentRequestId(shipmentRequest.getShipmentRequestId())
            .paymentDate(event.getPaymentDate())
            .totalAmount(shipmentRequest.getTotalAmount())
            .items(invoiceItems)
            .build();
        
        invoice = invoiceRepository.save(invoice);
        

        List<GoodsSoldEvent.SoldItem> soldItems = new ArrayList<>();
        for (ShipmentRequestItem item : shipmentRequest.getItems()) {
            GoodsSoldEvent.SoldItem soldItem = GoodsSoldEvent.SoldItem.builder()
                .itemCode(item.getItemCode())
                .quantity(item.getQuantity())
                .unitOfMeasure(item.getUnitOfMeasure())
                .build();
            soldItems.add(soldItem);
        }

        GoodsSoldEvent goodsSoldEvent = GoodsSoldEvent.builder()
            .shipmentRequestId(shipmentRequest.getShipmentRequestId())
            .invoiceId(invoice.getInvoiceId())
            .items(soldItems)
            .timestamp(System.currentTimeMillis())
            .build();

        rabbitTemplate.convertAndSend(
            RabbitMQConfig.INVENTORY_COMMAND_EXCHANGE,
            RabbitMQConfig.GOODS_SOLD_KEY,
            goodsSoldEvent
        );
    }

    @Transactional
    public void cancelShipmentRequest(String shipmentRequestId, String reason) {
        ShipmentRequest shipmentRequest = shipmentRequestRepository.findByShipmentRequestId(shipmentRequestId).orElse(null);
        if (shipmentRequest == null) {
            return;
        }

        shipmentRequest.setStatus(ShipmentRequestStatus.PAYMENT_EXPIRED);
        shipmentRequestRepository.save(shipmentRequest);

        List<CancelReservationEvent.CancelledItem> cancelledItems = new ArrayList<>();
        for (ShipmentRequestItem item : shipmentRequest.getItems()) {
            CancelReservationEvent.CancelledItem cancelledItem = CancelReservationEvent.CancelledItem.builder()
                .itemCode(item.getItemCode())
                .quantity(item.getQuantity())
                .warehouseCode("WH001")
                .build();
            cancelledItems.add(cancelledItem);
        }

        CancelReservationEvent cancelEvent = CancelReservationEvent.builder()
            .shipmentRequestId(shipmentRequestId)
            .items(cancelledItems)
            .reason(reason)
            .build();

        rabbitTemplate.convertAndSend(
            RabbitMQConfig.INVENTORY_COMMAND_EXCHANGE,
            RabbitMQConfig.CANCEL_RESERVATION_KEY,
            cancelEvent
        );
    }
    
    public void handleItemCreated(ItemCreatedEvent event) {
    	System.out.println(">>> [OrdersService] New item created: " + event.getItemCode());
        if (productPricingRepository.existsById(event.getItemCode())) {
            System.out.println(">>> [OrdersService] Pricing already exists for: " + event.getItemCode());
            return;
        }
        ProductPricing pricing = ProductPricing.builder()
            .itemCode(event.getItemCode())
            .itemName(event.getName())
            .unitOfMeasure(event.getUnitOfMeasure())
            .purchasePrice(event.getPurchasePrice())  
            .marginPercentage(15) 
            .build();
        
        pricing.calculateSellingPrice();

        productPricingRepository.save(pricing);
    	System.out.println("New item is created.");
    	System.out.println("Code: "+event.getItemCode());
    	System.out.println("Name: "+event.getName());
    	System.out.println("Price: "+event.getPurchasePrice());
    }
    
    public void handleStockReplenished(StockReplenishedEvent event) {
    	System.out.println("Replenished item: "+event.getItemCode());
    	System.out.println("New amount: "+event.getQuantity());
    }

    
    @Scheduled(cron = "0 0 8 * * *")
    @Transactional
    public void checkExpiredPayments() {
        List<ShipmentRequest> expiredRequests = shipmentRequestRepository.findExpiredByStatus(
            ShipmentRequestStatus.PAYMENT_PENDING, 
            LocalDate.now()
        );

        for (ShipmentRequest request : expiredRequests) {
            cancelShipmentRequest(request.getShipmentRequestId(), "Payment deadline expired");
        }
    }

    private OrderResponse convertToOrderResponse(Order order) {
        List<OrderItemResponse> itemResponses = new ArrayList<>();
        Integer totalAmount = 0;

        for (OrderItem item : order.getItems()) {
            OrderItemResponse itemResponse = OrderItemResponse.builder()
                .id(item.getId())
                .itemCode(item.getItemCode())
                .itemName(item.getItemName())
                .requestedQuantity(item.getRequestedQuantity())
                .unitOfMeasure(item.getUnitOfMeasure())
                .sellingPrice(item.getSellingPrice())
                .totalPrice(item.getTotalPrice())
                .build();
            itemResponses.add(itemResponse);
            totalAmount += item.getTotalPrice();
        }

        return OrderResponse.builder()
            .id(order.getId())
            .orderDate(order.getOrderDate())
            .customerCode(order.getCustomerCode())
            .customerName(order.getCustomerName())
            .deliveryAddress(order.getDeliveryAddress())
            .items(itemResponses)
            .totalAmount(totalAmount)
            .build();
    }

    private ShipmentRequestDTO convertToShipmentRequestDTO(ShipmentRequest request) {
        List<ShipmentRequestItemDTO> itemDTOs = new ArrayList<>();

        for (ShipmentRequestItem item : request.getItems()) {
            ShipmentRequestItemDTO itemDTO = ShipmentRequestItemDTO.builder()
                .itemCode(item.getItemCode())
                .itemName(item.getItemName())
                .quantity(item.getQuantity())
                .unitOfMeasure(item.getUnitOfMeasure())
                .sellingPrice(item.getSellingPrice())
                .totalPrice(item.getTotalPrice())
                .build();
            itemDTOs.add(itemDTO);
        }

        return ShipmentRequestDTO.builder()
            .id(request.getId())
            .shipmentRequestId(request.getShipmentRequestId())
            .orderId(request.getOrderId())
            .totalAmount(request.getTotalAmount())
            .paymentDeadline(request.getPaymentDeadline())
            .status(request.getStatus())
            .items(itemDTOs)
            .build();
    }
    
    public ShipmentRequestDTO getShipmentRequestByShipmentRequestId(String shipmentRequestId) {
        ShipmentRequest shipmentRequest = shipmentRequestRepository.findByShipmentRequestId(shipmentRequestId).orElse(null);
        if (shipmentRequest == null) {
            throw new RuntimeException("ShipmentRequest not found with id: " + shipmentRequestId);
        }
        return convertToShipmentRequestDTO(shipmentRequest);
    }

    
}
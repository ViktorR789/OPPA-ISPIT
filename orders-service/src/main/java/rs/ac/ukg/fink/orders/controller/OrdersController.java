package rs.ac.ukg.fink.orders.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rs.ac.ukg.fink.orders.dto.*;
import rs.ac.ukg.fink.orders.service.OrdersService;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrdersController {

    private final OrdersService ordersService;

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        List<OrderResponse> orders = ordersService.getAllOrders();
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id) {
        OrderResponse order = ordersService.getOrderById(id);
        return ResponseEntity.ok(order);
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody CreateOrderRequestDTO request) {
        OrderResponse order = ordersService.createOrder(request);
        return ResponseEntity.ok(order);
    }

    @PostMapping("/confirm")
    public ResponseEntity<ShipmentRequestDTO> confirmOrder(@RequestBody ConfirmOrderRequestDTO request) {
        ShipmentRequestDTO shipmentRequest = ordersService.confirmOrder(request);
        return ResponseEntity.ok(shipmentRequest);
    }

    @GetMapping("/shipment/{shipmentRequestId}")
    public ResponseEntity<ShipmentRequestDTO> getShipmentRequest(@PathVariable String shipmentRequestId) {
        ShipmentRequestDTO shipmentRequest = ordersService.getShipmentRequestByShipmentRequestId(shipmentRequestId);
        return ResponseEntity.ok(shipmentRequest);
    }

}
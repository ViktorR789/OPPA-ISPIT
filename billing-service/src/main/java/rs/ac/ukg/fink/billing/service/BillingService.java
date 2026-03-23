package rs.ac.ukg.fink.billing.service;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import rs.ac.ukg.fink.billing.config.RabbitMQConfig;
import rs.ac.ukg.fink.billing.dto.PaymentRequest;
import rs.ac.ukg.fink.billing.event.PaymentConfirmedEvent;

@Service
@RequiredArgsConstructor
public class BillingService {

    private final RabbitTemplate rabbitTemplate;

    public void processPayment(PaymentRequest request) {
        System.out.println("Processing payment for: " + request.getShipmentRequestId());
        
        PaymentConfirmedEvent event = PaymentConfirmedEvent.builder()
            .shipmentRequestId(request.getShipmentRequestId())
            .paymentDate(request.getPaymentDate() != null ? request.getPaymentDate() : java.time.LocalDate.now())
            .timestamp(System.currentTimeMillis())
            .build();

        System.out.println("Sending PaymentConfirmedEvent to RabbitMQ");
        
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.ORDERS_EXCHANGE,
            RabbitMQConfig.PAYMENT_CONFIRMED_KEY,
            event
        );
    }
}
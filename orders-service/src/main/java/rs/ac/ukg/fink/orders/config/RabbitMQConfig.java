package rs.ac.ukg.fink.orders.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String ORDERS_EXCHANGE = "orders.exchange";
    public static final String INVENTORY_EXCHANGE = "inventory.exchange";
    public static final String INVENTORY_COMMAND_EXCHANGE = "inventory.command.exchange";

    public static final String ITEM_CREATED_QUEUE = "orders.item.created.queue";
    public static final String STOCK_REPLENISHED_QUEUE = "orders.stock.replenished.queue";
    public static final String STOCK_RESERVED_QUEUE = "orders.stock.reserved.queue";
    public static final String STOCK_RESERVATION_FAILED_QUEUE = "orders.stock.reservation.failed.queue";
    public static final String PAYMENT_CONFIRMED_QUEUE = "orders.payment.confirmed.queue";

    public static final String ITEM_CREATED_KEY = "item.created";
    public static final String STOCK_REPLENISHED_KEY = "stock.replenished";
    public static final String STOCK_RESERVED_KEY = "stock.reserved";
    public static final String STOCK_RESERVATION_FAILED_KEY = "stock.reservation.failed";
    public static final String PAYMENT_CONFIRMED_KEY = "payment.confirmed";

    public static final String RESERVE_STOCK_KEY = "reserve.stock";
    public static final String CANCEL_RESERVATION_KEY = "cancel.reservation";
    public static final String GOODS_SOLD_KEY = "goods.sold";

    @Bean
    public TopicExchange ordersExchange() {
        return new TopicExchange(ORDERS_EXCHANGE, true, false);
    }

    @Bean
    public TopicExchange inventoryExchange() {
        return new TopicExchange(INVENTORY_EXCHANGE, true, false);
    }

    @Bean
    public TopicExchange inventoryCommandExchange() {
        return new TopicExchange(INVENTORY_COMMAND_EXCHANGE, true, false);
    }

    @Bean
    public Queue itemCreatedQueue() {
        return new Queue(ITEM_CREATED_QUEUE, true);
    }

    @Bean
    public Queue stockReplenishedQueue() {
        return new Queue(STOCK_REPLENISHED_QUEUE, true);
    }

    @Bean
    public Queue stockReservedQueue() {
        return new Queue(STOCK_RESERVED_QUEUE, true);
    }

    @Bean
    public Queue stockReservationFailedQueue() {
        return new Queue(STOCK_RESERVATION_FAILED_QUEUE, true);
    }

    @Bean
    public Queue paymentConfirmedQueue() {
        return new Queue(PAYMENT_CONFIRMED_QUEUE, true);
    }

    @Bean
    public Binding itemCreatedBinding() {
        return BindingBuilder.bind(itemCreatedQueue()).to(inventoryExchange()).with(ITEM_CREATED_KEY);
    }

    @Bean
    public Binding stockReplenishedBinding() {
        return BindingBuilder.bind(stockReplenishedQueue()).to(inventoryExchange()).with(STOCK_REPLENISHED_KEY);
    }

    
    @Bean
    public Binding stockReservedBinding() {
        return BindingBuilder.bind(stockReservedQueue()).to(inventoryExchange()).with(STOCK_RESERVED_KEY);
    }

    @Bean
    public Binding stockReservationFailedBinding() {
        return BindingBuilder.bind(stockReservationFailedQueue()).to(inventoryExchange()).with(STOCK_RESERVATION_FAILED_KEY);  //zamenio sam
    }

    @Bean
    public Binding paymentConfirmedBinding() {
        return BindingBuilder.bind(paymentConfirmedQueue()).to(ordersExchange()).with(PAYMENT_CONFIRMED_KEY);
    }

    @Bean
    public MessageConverter messageConverter() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        return new Jackson2JsonMessageConverter(mapper);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }
}
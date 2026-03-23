package rs.ac.ukg.fink.inventory.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@Configuration
public class RabbitMQConfig {

	//inventory emituje dogadjaje
    public static final String INVENTORY_EXCHANGE = "inventory.exchange";
    //inventory prima komande od ostalih npr. orders
    public static final String INVENTORY_COMMAND_EXCHANGE = "inventory.command.exchange";

    //inventory prima
    public static final String RESERVE_STOCK_QUEUE = "inventory.reserve.stock.queue";
    public static final String CANCEL_RESERVATION_QUEUE = "inventory.cancel.reservation.queue";
    public static final String GOODS_SOLD_QUEUE = "inventory.goods.sold.queue";


    public static final String ITEM_CREATED_KEY = "item.created";
    public static final String STOCK_REPLENISHED_KEY = "stock.replenished";
    public static final String STOCK_RESERVED_KEY = "stock.reserved";
    public static final String STOCK_RESERVATION_FAILED_KEY = "stock.reservation.failed";

    public static final String RESERVE_STOCK_KEY = "reserve.stock";
    public static final String CANCEL_RESERVATION_KEY = "cancel.reservation";
    public static final String GOODS_SOLD_KEY = "goods.sold";

    @Bean
    public TopicExchange inventoryExchange() {
        return new TopicExchange(INVENTORY_EXCHANGE, true, false);
    }

    @Bean
    public TopicExchange inventoryCommandExchange() {
        return new TopicExchange(INVENTORY_COMMAND_EXCHANGE, true, false);
    }

    @Bean
    public Queue reserveStockQueue() {
        return new Queue(RESERVE_STOCK_QUEUE, true);
    }

    @Bean
    public Queue cancelReservationQueue() {
        return new Queue(CANCEL_RESERVATION_QUEUE, true);
    }

    @Bean
    public Queue goodsSoldQueue() {
        return new Queue(GOODS_SOLD_QUEUE, true);
    }

    @Bean
    public Binding reserveStockBinding() {
        return BindingBuilder.bind(reserveStockQueue()).to(inventoryCommandExchange()).with(RESERVE_STOCK_KEY);
    }

    @Bean
    public Binding cancelReservationBinding() {
        return BindingBuilder.bind(cancelReservationQueue()).to(inventoryCommandExchange()).with(CANCEL_RESERVATION_KEY);
    }

    @Bean
    public Binding goodsSoldBinding() {
        return BindingBuilder.bind(goodsSoldQueue()).to(inventoryCommandExchange()).with(GOODS_SOLD_KEY);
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
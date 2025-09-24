package com.ntt.dispatch_orchestrator_consumer.config;

import com.ntt.avro.ShipmentEvent;
import io.confluent.kafka.serializers.KafkaAvroDeserializer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConsumerConfig {

    @Value("${spring.kafka.bootstrap-servers}") private String bootstrap;
    @Value("${spring.kafka.properties.schema.registry.url}") private String schemaRegistryUrl;
    @Value("${app.kafka.group-id:dispatch-g1}") private String groupId;

    @Bean
    public DefaultKafkaConsumerFactory<String, ShipmentEvent> shipmentConsumerFactory(){
        Map<String,Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, KafkaAvroDeserializer.class);
        props.put("schema.registry.url", schemaRegistryUrl);
        props.put("specific.avro.reader", true);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        return new DefaultKafkaConsumerFactory<>(props);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, ShipmentEvent> avroKafkaListenerContainerFactory(){
        var f = new ConcurrentKafkaListenerContainerFactory<String, ShipmentEvent>();
        f.setConsumerFactory(shipmentConsumerFactory());
        f.setConcurrency(1); // respetar orden por key
        return f;
    }
}

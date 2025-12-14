package ru.rsatu.supplier.service.saga;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.common.serialization.Serializer;
import ru.rsatu.saga.data.SagaEvent;

public class OfferSagaSerializer implements Serializer<SagaEvent<Object>> {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public byte[] serialize(String s, SagaEvent<Object> objectSagaEvent) {
        try {
            return objectMapper.writeValueAsBytes(objectSagaEvent);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}

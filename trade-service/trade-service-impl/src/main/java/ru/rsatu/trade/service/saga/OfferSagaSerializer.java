package ru.rsatu.trade.service.saga;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.common.serialization.Serializer;
import ru.rsatu.model.kafka.OfferNotificationRecord;
import ru.rsatu.saga.data.SagaEvent;

public class OfferSagaSerializer implements Serializer<SagaEvent<OfferNotificationRecord>> {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public byte[] serialize(String s, SagaEvent<OfferNotificationRecord> offerNotificationRecordSagaEvent) {
        try {
            return objectMapper.writeValueAsBytes(offerNotificationRecordSagaEvent);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}

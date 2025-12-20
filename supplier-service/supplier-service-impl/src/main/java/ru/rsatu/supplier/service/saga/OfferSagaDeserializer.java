package ru.rsatu.supplier.service.saga;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.serialization.Deserializer;
import ru.rsatu.model.kafka.OfferNotificationRecord;
import ru.rsatu.saga.data.SagaEvent;

import java.io.IOException;

@Slf4j
public class OfferSagaDeserializer implements Deserializer<SagaEvent<OfferNotificationRecord>> {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public SagaEvent<OfferNotificationRecord> deserialize(String s, byte[] bytes) {
        try {
            return objectMapper.readValue(bytes, new TypeReference<SagaEvent<OfferNotificationRecord>>() {
            });
        } catch (IOException e) {
            log.warn(String.format("wrong message format, msg = [%s]", s), e);
            return null;
        }
    }
}

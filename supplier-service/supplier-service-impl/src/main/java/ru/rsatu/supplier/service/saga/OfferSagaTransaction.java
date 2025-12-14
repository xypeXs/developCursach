package ru.rsatu.supplier.service.saga;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.smallrye.common.annotation.Blocking;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.serialization.Deserializer;
import org.apache.kafka.common.serialization.Serializer;
import org.eclipse.microprofile.reactive.messaging.Acknowledgment;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import ru.rsatu.model.kafka.KafkaConstant;
import ru.rsatu.model.kafka.OfferNotificationRecord;
import ru.rsatu.saga.data.SagaEvent;
import ru.rsatu.saga.data.SagaEventProcessingResult;
import ru.rsatu.saga.exception.SagaTransactionException;
import ru.rsatu.saga.spi.SagaController;
import ru.rsatu.saga.spi.SagaEventPublisher;
import ru.rsatu.supplier.constant.Constants;

import java.io.IOException;
import java.util.Map;

@Slf4j
@ApplicationScoped
public class OfferSagaTransaction extends SagaController<OfferNotificationRecord, Object> implements Serializer<SagaEvent<Object>>, Deserializer<SagaEvent<OfferNotificationRecord>> {

    @Inject
    @Channel(KafkaConstant.Topic.OFFER_NOTIFICATION_ROLLBACK)
    Emitter<SagaEvent<Object>> offerNotificationRollbackEmitter;

    @Inject
    ObjectMapper objectMapper;

    @Blocking
    @Incoming(KafkaConstant.Topic.OFFER_NOTIFICATION)
    @Acknowledgment(Acknowledgment.Strategy.POST_PROCESSING)
    public void processIncomingEventCommit(SagaEvent<OfferNotificationRecord> incomingEvent) {
        log.info("Processing offer notification. Start, event = {}", incomingEvent);
        super.processIncomingEventCommit(incomingEvent);
        log.info("Processing offer notification. Finish, event = {}", incomingEvent);
    }

    @Override
    public SagaEventProcessingResult<Object> process(OfferNotificationRecord payload) throws SagaTransactionException {
        if (payload.getGoodId() % 2 == 0) {
            throw new SagaTransactionException();
        }

        return new SagaEventProcessingResult<>();
    }

    @Override
    public void processRollBack(String externalId) {
        // no rollbacks
    }

    @Override
    protected SagaEventPublisher<Object> getCommitEventPublisher() {
        return null;
    }

    @Override
    protected SagaEventPublisher<?> getRollbackEventPublisher() {
        return (event) -> offerNotificationRollbackEmitter.send(event);
    }

    @Override
    protected String getServiceSysName() {
        return Constants.SERVICE_NAME;
    }

    @Override
    public void configure(Map<String, ?> configs, boolean isKey) {
        Serializer.super.configure(configs, isKey);
    }

    @Override
    public byte[] serialize(String s, SagaEvent<Object> objectSagaEvent) {
        try {
            return objectMapper.writeValueAsBytes(objectSagaEvent);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public SagaEvent<OfferNotificationRecord> deserialize(String s, byte[] bytes) {
        try {
            return objectMapper.readValue(bytes, new TypeReference<SagaEvent<OfferNotificationRecord>>() {});
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void close() {
        Serializer.super.close();
    }
}

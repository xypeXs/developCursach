package ru.rsatu.trade.service.saga;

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
import ru.rsatu.trade.constant.Constants;
import ru.rsatu.trade.entity.SupplierOffer;
import ru.rsatu.trade.mapper.OfferMapper;
import ru.rsatu.trade.service.OfferService;

import java.io.IOException;
import java.util.Map;

@Slf4j
@ApplicationScoped
public class OfferSagaTransaction extends SagaController<SupplierOffer, OfferNotificationRecord> implements Serializer<SagaEvent<OfferNotificationRecord>>, Deserializer<SagaEvent<OfferNotificationRecord>> {

    @Inject
    OfferService offerService;

    @Inject
    OfferMapper offerMapper;

    @Inject
    ObjectMapper objectMapper;

    @Inject
    @Channel(KafkaConstant.Topic.OFFER_NOTIFICATION)
    Emitter<SagaEvent<OfferNotificationRecord>> offerNotificationEmitter;

    @Blocking
    @Incoming(KafkaConstant.Topic.OFFER_NOTIFICATION_ROLLBACK)
    @Acknowledgment(Acknowledgment.Strategy.POST_PROCESSING)
    public void processIncomingEventRollback(SagaEvent<OfferNotificationRecord> incomingEvent) {
        log.info("Processing offer notification rollback. Start, event = {}", incomingEvent);
        super.processIncomingEventRollback(incomingEvent);
        log.info("Processing offer notification rollback. Finish, event = {}", incomingEvent);
    }

    @Override
    public SagaEventProcessingResult<OfferNotificationRecord> process(SupplierOffer payload) throws SagaTransactionException {
        try {
            offerService.createSupplierGoodOffer(payload);
            return new SagaEventProcessingResult<>(payload.getId().toString(), offerMapper.mapToOfferNotificationRecord(payload));
        } catch (Exception e) {
            throw new SagaTransactionException(e.getMessage(), e);
        }
    }

    @Override
    public void processRollBack(String externalId) {
        offerService.deleteSupplierGoodOffer(Long.parseLong(externalId));
    }

    @Override
    protected SagaEventPublisher<OfferNotificationRecord> getCommitEventPublisher() {
        return (event) -> offerNotificationEmitter.send(event);
    }

    @Override
    protected SagaEventPublisher<?> getRollbackEventPublisher() {
        return null;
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
    public byte[] serialize(String s, SagaEvent<OfferNotificationRecord> offerNotificationRecordSagaEvent) {
        try {
            return objectMapper.writeValueAsBytes(offerNotificationRecordSagaEvent);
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

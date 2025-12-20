package ru.rsatu.trade.service.saga;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.smallrye.common.annotation.Blocking;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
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

@Slf4j
@ApplicationScoped
public class OfferSagaTransaction extends SagaController<SupplierOffer, OfferNotificationRecord> {

    @Inject
    OfferService offerService;

    @Inject
    OfferMapper offerMapper;

    @Inject
    ObjectMapper objectMapper;

    @Inject
    @Channel(KafkaConstant.Topic.OFFER_NOTIFICATION)
    Emitter<SagaEvent<OfferNotificationRecord>> offerNotificationEmitter;

    @Override
    @Blocking
    @Incoming(KafkaConstant.Topic.OFFER_NOTIFICATION_ROLLBACK)
    @Acknowledgment(Acknowledgment.Strategy.POST_PROCESSING)
    public void processIncomingEventRollback(SagaEvent<OfferNotificationRecord> incomingEvent) {
        if (incomingEvent == null) {
            return;
        }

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
        if (externalId != null) {
            offerService.deleteSupplierGoodOffer(Long.parseLong(externalId));
        }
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
}

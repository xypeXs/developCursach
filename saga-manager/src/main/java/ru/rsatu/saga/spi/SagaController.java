package ru.rsatu.saga.spi;

import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import ru.rsatu.saga.data.SagaEvent;
import ru.rsatu.saga.data.SagaEventProcessingResult;
import ru.rsatu.saga.data.SagaStateEnum;
import ru.rsatu.saga.entity.SagaOperation;
import ru.rsatu.saga.exception.SagaTransactionException;
import ru.rsatu.saga.service.SagaOperationManager;
import ru.rsatu.saga.service.SagaTransactionManager;

@Slf4j
public abstract class SagaController<In, Out> {

    @Inject
    SagaTransactionManager sagaTransactionManager;

    @Inject
    SagaOperationManager sagaOperationManager;

    public void processIncomingEventCommit(SagaEvent<In> incomingEvent) throws SagaTransactionException {
        SagaOperation sagaOperation = null;
        try {
            sagaOperation = sagaOperationManager.createOperation(incomingEvent.getTransactionId(), incomingEvent.getOperationId(), getServiceSysName());
            SagaEventProcessingResult<Out> processingResult = process(incomingEvent.getPayload());
            commitOperation(sagaOperation, processingResult);
        } catch (SagaTransactionException e) {
            log.error(String.format("Error processing saga transaction event=[%s]", incomingEvent), e);
            processRollBack(sagaOperation.getExternalId());
            rollbackOperation(sagaOperation);
            throw e;
        }
    }

    public void processIncomingEventRollback(SagaEvent<Out> incomingEvent) {
        SagaOperation sagaOperation = sagaOperationManager.getOperationParent(incomingEvent.getOperationId());
        processRollBack(sagaOperation.getExternalId());
        rollbackOperation(sagaOperation);
    }

    public abstract SagaEventProcessingResult<Out> process(In payload) throws SagaTransactionException;

    public abstract void processRollBack(String externalId);

    public void commitOperation(SagaOperation sagaOperation, SagaEventProcessingResult<Out> result) {
        sagaOperationManager.setExternalId(sagaOperation, result.getOperationExternalId());
        SagaEvent<Out> sagaEvent = SagaEvent.from(sagaOperation, result.getPayload());
        SagaEventPublisher<Out> sagaEventPublisher = getCommitEventPublisher();
        if (sagaEventPublisher != null) {
            sagaEventPublisher.publish(sagaEvent);
        } else {
            sagaTransactionManager.setState(sagaOperation.getTransaction(), SagaStateEnum.COMMITED);
        }
        sagaOperationManager.setState(sagaOperation, SagaStateEnum.COMMITED);
    }

    public void rollbackOperation(SagaOperation sagaOperation) {
        SagaEventPublisher sagaEventPublisher = getRollbackEventPublisher();
        if (sagaEventPublisher != null) {
            SagaEvent<?> sagaEvent = SagaEvent.from(sagaOperation, null);
            sagaEventPublisher.publish(sagaEvent);
        } else {
            sagaTransactionManager.setState(sagaOperation.getTransaction(), SagaStateEnum.ROLLBACK);
        }
        sagaOperationManager.setState(sagaOperation, SagaStateEnum.ROLLBACK);
    }


    protected abstract SagaEventPublisher<Out> getCommitEventPublisher();

    protected abstract SagaEventPublisher getRollbackEventPublisher();

    protected abstract String getServiceSysName();
}

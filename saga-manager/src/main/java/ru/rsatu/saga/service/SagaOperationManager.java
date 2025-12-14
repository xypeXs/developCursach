package ru.rsatu.saga.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import ru.rsatu.saga.entity.SagaOperation;
import ru.rsatu.saga.repository.SagaOperationRepository;
import ru.rsatu.saga.entity.SagaService;
import ru.rsatu.saga.repository.SagaServiceRepository;
import ru.rsatu.saga.entity.SagaState;
import ru.rsatu.saga.data.SagaStateEnum;
import ru.rsatu.saga.repository.SagaStateRepository;
import ru.rsatu.saga.entity.SagaTransaction;

import java.util.Optional;

@ApplicationScoped
public class SagaOperationManager {

    @Inject
    SagaTransactionManager sagaTransactionManager;

    @Inject
    SagaOperationRepository sagaOperationRepository;

    @Inject
    SagaServiceRepository sagaServiceRepository;

    @Inject
    SagaStateRepository sagaStateRepository;

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public SagaOperation createOperation(Long transactionId, Long previousOperationId, String serviceSysName) {
        SagaTransaction sagaTransaction = getOrCreateTransaction(transactionId);
        return createOperation(sagaTransaction, serviceSysName, previousOperationId);
    }

    protected SagaTransaction getOrCreateTransaction(Long transactionId) {
        return Optional.ofNullable(transactionId)
                .map(sagaTransactionManager::getTransaction)
                .orElseGet(() -> sagaTransactionManager.createTransaction());
    }

    @Transactional(Transactional.TxType.REQUIRED)
    public SagaOperation createOperation(SagaTransaction sagaTransaction, String serviceSysName, Long previousOperationId) {
        SagaService sagaService = sagaServiceRepository.findBySysName(serviceSysName);
        SagaState sagaState = sagaStateRepository.findBySysName(SagaStateEnum.PENDING);

        SagaOperation sagaOperation = new SagaOperation();
        sagaOperation.setTransaction(sagaTransaction);
        sagaOperation.setState(sagaState);
        sagaOperation.setService(sagaService);
        sagaOperation.setPreviousOperationId(previousOperationId);

        sagaOperationRepository.persist(sagaOperation);
        return sagaOperation;
    }

    @Transactional
    public SagaOperation getOperationParent(Long operationId) {
        return Optional.ofNullable(sagaOperationRepository.findById(operationId))
                .map(SagaOperation::getPreviousOperationId)
                .map(sagaOperationRepository::findById)
                .orElse(null);
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public SagaOperation setState(SagaOperation sagaOperation, SagaStateEnum sagaStateEnum) {
        sagaOperation = sagaOperationRepository.findById(sagaOperation.getId());
        SagaState sagaState = sagaStateRepository.findBySysName(sagaStateEnum);
        sagaOperation.setState(sagaState);
        sagaOperationRepository.persist(sagaOperation);
        return sagaOperation;
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public SagaOperation setExternalId(SagaOperation sagaOperation, String externalId) {
        sagaOperation = sagaOperationRepository.findById(sagaOperation.getId());

        sagaOperation.setExternalId(externalId);

        sagaOperationRepository.persist(sagaOperation);

        return sagaOperation;
    }
}

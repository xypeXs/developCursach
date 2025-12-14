package ru.rsatu.saga.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import ru.rsatu.saga.entity.SagaState;
import ru.rsatu.saga.data.SagaStateEnum;
import ru.rsatu.saga.repository.SagaStateRepository;
import ru.rsatu.saga.entity.SagaTransaction;
import ru.rsatu.saga.repository.SagaTransactionRepository;

@ApplicationScoped
public class SagaTransactionManager {

    @Inject
    SagaTransactionRepository sagaTransactionRepository;

    @Inject
    SagaStateRepository sagaStateRepository;

    @Transactional(Transactional.TxType.REQUIRED)
    public SagaTransaction getTransaction(Long id) {
        if (id == null) {
            return null;
        }
        return sagaTransactionRepository.findById(id);
    }

    @Transactional(Transactional.TxType.REQUIRED)
    public SagaTransaction createTransaction() {
        SagaState sagaState = sagaStateRepository.findBySysName(SagaStateEnum.PENDING);

        SagaTransaction sagaTransaction = new SagaTransaction();

        sagaTransaction.setState(sagaState);

        sagaTransactionRepository.persist(sagaTransaction);
        return sagaTransaction;
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public SagaTransaction setState(SagaTransaction sagaTransaction, SagaStateEnum sagaStateEnum) {
        sagaTransaction = sagaTransactionRepository.findById(sagaTransaction.getId());
        SagaState sagaState = sagaStateRepository.findBySysName(sagaStateEnum);
        sagaTransaction.setState(sagaState);
        sagaTransactionRepository.persist(sagaTransaction);
        return sagaTransaction;
    }
}

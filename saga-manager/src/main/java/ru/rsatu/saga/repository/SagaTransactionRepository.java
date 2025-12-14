package ru.rsatu.saga.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import ru.rsatu.saga.entity.SagaTransaction;

@ApplicationScoped
public class SagaTransactionRepository implements PanacheRepository<SagaTransaction> {
}

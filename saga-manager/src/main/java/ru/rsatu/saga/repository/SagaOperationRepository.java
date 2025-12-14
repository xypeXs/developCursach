package ru.rsatu.saga.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import ru.rsatu.saga.entity.SagaOperation;

@ApplicationScoped
public class SagaOperationRepository implements PanacheRepository<SagaOperation> {

    public SagaOperation findByExternalIdAndServiceId(String externalId, Long serviceId) {
        return find("externalId=?1 and serviceId=?2", externalId, serviceId).firstResult();
    }
}

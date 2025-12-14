package ru.rsatu.saga.repository;

import io.quarkus.cache.CacheResult;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import ru.rsatu.saga.entity.SagaState;
import ru.rsatu.saga.data.SagaStateEnum;

@ApplicationScoped
public class SagaStateRepository implements PanacheRepository<SagaState> {

    public SagaState findBySysName(SagaStateEnum sagaStateEnum) {
        return findBySysName(sagaStateEnum.getSysName());
    }

    @CacheResult(cacheName = "SagaState.findBySysName")
    public SagaState findBySysName(String sysName) {
        return find("sysName=?1", sysName).firstResult();
    }
}

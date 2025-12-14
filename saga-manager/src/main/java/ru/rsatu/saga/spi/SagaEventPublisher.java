package ru.rsatu.saga.spi;


import ru.rsatu.saga.data.SagaEvent;

public interface SagaEventPublisher<T> {

    void publish(SagaEvent<T> event);
}

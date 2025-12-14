package ru.rsatu.saga.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.rsatu.saga.entity.SagaOperation;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SagaEvent<T> {

    private Long transactionId;
    private Long operationId;
    private Long operationServiceId;
    private T payload;

    public static <I> SagaEvent<I> from(SagaOperation operation, I payload) {
        return new SagaEvent<>(
                operation.getTransaction().getId(),
                operation.getId(),
                operation.getService().getId(),
                payload
        );
    }

    public static <I> SagaEvent<I> from(I payload) {
        return new SagaEvent<>(null, null, null, payload);
    }
}

package ru.rsatu.saga.data;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.rsatu.saga.entity.SagaOperation;
import ru.rsatu.saga.validation.SagaValidationGroup;
import ru.rsatu.saga.validation.Validation;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SagaEvent<T> {

    @NotNull(message = Validation.Message.TRANSACTION_ID_EMPTY, groups = SagaValidationGroup.class)
    private Long transactionId;
    @NotNull(message = Validation.Message.OPERATION_ID_EMPTY, groups = SagaValidationGroup.class)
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

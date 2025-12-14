package ru.rsatu.saga.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SagaEventProcessingResult<T> {

    private String operationExternalId;
    private T payload;
}

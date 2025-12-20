package ru.rsatu.saga.validation;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Validation {

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class Message {
        public static final String TRANSACTION_ID_EMPTY = "Идентификатор транзакции САГИ не заполнен";
        public static final String OPERATION_ID_EMPTY = "Идентификатор операции САГИ не заполнен";
    }
}

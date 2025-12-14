package ru.rsatu.saga.data;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SagaStateEnum {

    PENDING("pending"),
    COMMITED("commited"),
    ROLLBACK("rollback")

    ;

    private final String sysName;
}

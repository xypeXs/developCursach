package ru.rsatu.saga.exception;

public class SagaTransactionException extends Exception {
    public SagaTransactionException() {
    }

    public SagaTransactionException(String message) {
        super(message);
    }
    
    public SagaTransactionException(String message, Throwable cause) {
        super(message, cause);
    }
}

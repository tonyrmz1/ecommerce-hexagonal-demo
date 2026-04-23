package com.ecommerce.application.ports;

/**
 * Resultado de un procesamiento de pago.
 */
public class PaymentResultDto {
    private final boolean success;
    private final String transactionId;
    private final String errorMessage;

    public PaymentResultDto(boolean success, String transactionId, String errorMessage) {
        this.success = success;
        this.transactionId = transactionId;
        this.errorMessage = errorMessage;
    }

    public static PaymentResultDto success(String transactionId) {
        return new PaymentResultDto(true, transactionId, null);
    }

    public static PaymentResultDto failure(String errorMessage) {
        return new PaymentResultDto(false, null, errorMessage);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}


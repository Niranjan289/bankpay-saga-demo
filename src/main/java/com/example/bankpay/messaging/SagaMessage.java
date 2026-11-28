package com.example.bankpay.messaging;

import java.math.BigDecimal;
import java.util.UUID;

public record SagaMessage(
    String messageId, UUID sagaId, String type,
    String fromAccount, String toAccount, BigDecimal amount, String reason
) {}

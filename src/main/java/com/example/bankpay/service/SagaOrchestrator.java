package com.example.bankpay.service;

import com.example.bankpay.domain.*;
import com.example.bankpay.messaging.SagaMessage;
import com.example.bankpay.repo.SagaRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.math.BigDecimal;

@Service
public class SagaOrchestrator {
    public static final String COMMANDS="bankpay.saga.commands";
    private final SagaRepository sagas;
    private final KafkaTemplate<String,SagaMessage> kafka;
    public SagaOrchestrator(SagaRepository sagas, KafkaTemplate<String,SagaMessage> kafka) {
        this.sagas=sagas; this.kafka=kafka;
    }

    @Transactional
    public SagaInstance start(String key, String from, String to, BigDecimal amount) {
        if (key==null || key.isBlank()) throw new IllegalArgumentException("Idempotency-Key is required");
        if (amount==null || amount.signum()<=0) throw new IllegalArgumentException("Amount must be positive");
        if (from.equals(to)) throw new IllegalArgumentException("Source and destination must differ");
        var existing=sagas.findByIdempotencyKey(key);
        if(existing.isPresent()) return existing.get();
        var saga=new SagaInstance(UUID.randomUUID(),key,from,to,amount);
        sagas.saveAndFlush(saga);
        send(saga,"RESERVE_FUNDS",null);
        return saga;
    }

    @Transactional
    public void onEvent(SagaMessage event) {
        var optional=sagas.findById(event.sagaId());
        if(optional.isEmpty()) return;
        var saga=optional.get();
        switch(event.type()) {
            case "FUNDS_RESERVED" -> {
                if(saga.getStatus()!=SagaStatus.STARTED) return;
                saga.setStatus(SagaStatus.FUNDS_RESERVED);
                send(saga,"CREDIT_BENEFICIARY",null);
            }
            case "BENEFICIARY_CREDITED" -> {
                if(saga.getStatus()!=SagaStatus.FUNDS_RESERVED) return;
                saga.setStatus(SagaStatus.BENEFICIARY_CREDITED);
                send(saga,"CONFIRM_DEBIT",null);
            }
            case "DEBIT_CONFIRMED" -> {
                if(saga.getStatus()!=SagaStatus.BENEFICIARY_CREDITED) return;
                saga.setStatus(SagaStatus.COMPLETED);
            }
            case "STEP_FAILED" -> {
                if(saga.getStatus()==SagaStatus.COMPLETED || saga.getStatus()==SagaStatus.COMPENSATED) return;
                saga.setLastError(event.reason());
                if(saga.getStatus()==SagaStatus.FUNDS_RESERVED || saga.getStatus()==SagaStatus.BENEFICIARY_CREDITED) {
                    saga.setStatus(SagaStatus.COMPENSATING);
                    send(saga,"RELEASE_FUNDS",event.reason());
                } else {
                    saga.setStatus(SagaStatus.FAILED);
                }
            }
            case "FUNDS_RELEASED" -> saga.setStatus(SagaStatus.COMPENSATED);
            case "COMPENSATION_FAILED" -> { saga.setStatus(SagaStatus.COMPENSATION_PENDING); saga.setLastError(event.reason()); }
            default -> { }
        }
    }

    private void send(SagaInstance saga, String type, String reason) {
        var message=new SagaMessage(UUID.randomUUID().toString(),saga.getSagaId(),type,
            saga.getFromAccount(),saga.getToAccount(),saga.getAmount(),reason);
        kafka.send(COMMANDS,saga.getSagaId().toString(),message);
    }
}

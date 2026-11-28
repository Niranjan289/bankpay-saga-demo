package com.example.bankpay.service;

import com.example.bankpay.domain.*;
import com.example.bankpay.messaging.SagaMessage;
import com.example.bankpay.repo.*;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class ParticipantService {
    private static final String EVENTS="bankpay.saga.events";
    private final AccountRepository accounts;
    private final ProcessedCommandRepository processed;
    private final KafkaTemplate<String,SagaMessage> kafka;
    public ParticipantService(AccountRepository accounts, ProcessedCommandRepository processed,
                              KafkaTemplate<String,SagaMessage> kafka) {
        this.accounts=accounts; this.processed=processed; this.kafka=kafka;
    }

    @KafkaListener(topics=SagaOrchestrator.COMMANDS)
    @Transactional
    public void handle(SagaMessage command) {
        String consumer="account-participant";
        if(processed.existsByConsumerNameAndCommandId(consumer,command.messageId())) return;
        try {
            switch(command.type()) {
                case "RESERVE_FUNDS" -> reserve(command);
                case "CREDIT_BENEFICIARY" -> credit(command);
                case "CONFIRM_DEBIT" -> confirm(command);
                case "RELEASE_FUNDS" -> release(command);
                default -> { return; }
            }
            processed.save(new ProcessedCommand(consumer,command.messageId()));
        } catch (RuntimeException ex) {
            // Failure event is emitted; a production implementation should persist it via an outbox.
            publish(command, command.type().equals("RELEASE_FUNDS") ? "COMPENSATION_FAILED" : "STEP_FAILED", ex.getMessage());
            processed.save(new ProcessedCommand(consumer,command.messageId()));
        }
    }

    private void reserve(SagaMessage m) {
        var from=accounts.findLocked(m.fromAccount()).orElseThrow(()->new IllegalArgumentException("Source account not found"));
        if(!from.isActive()) throw new IllegalStateException("Source account is inactive");
        if(from.getBalance().compareTo(m.amount())<0) throw new IllegalStateException("Insufficient funds");
        from.setBalance(from.getBalance().subtract(m.amount()));
        publish(m,"FUNDS_RESERVED",null);
    }
    private void credit(SagaMessage m) {
        var to=accounts.findLocked(m.toAccount()).orElseThrow(()->new IllegalArgumentException("Destination account not found"));
        if(!to.isActive()) throw new IllegalStateException("Destination account is inactive");
        to.setBalance(to.getBalance().add(m.amount()));
        publish(m,"BENEFICIARY_CREDITED",null);
    }
    private void confirm(SagaMessage m) { publish(m,"DEBIT_CONFIRMED",null); }
    private void release(SagaMessage m) {
        var from=accounts.findLocked(m.fromAccount()).orElseThrow(()->new IllegalArgumentException("Source account not found"));
        from.setBalance(from.getBalance().add(m.amount()));
        publish(m,"FUNDS_RELEASED",null);
    }
    private void publish(SagaMessage m,String type,String reason) {
        kafka.send(EVENTS,m.sagaId().toString(),new SagaMessage(UUID.randomUUID().toString(),m.sagaId(),type,
            m.fromAccount(),m.toAccount(),m.amount(),reason));
    }
}

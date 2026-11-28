package com.example.bankpay.messaging;

import com.example.bankpay.service.SagaOrchestrator;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class SagaEventListener {
    private final SagaOrchestrator orchestrator;
    public SagaEventListener(SagaOrchestrator orchestrator){this.orchestrator=orchestrator;}
    @KafkaListener(topics="bankpay.saga.events")
    public void onEvent(SagaMessage event){ orchestrator.onEvent(event); }
}

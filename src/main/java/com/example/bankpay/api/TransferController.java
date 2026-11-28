package com.example.bankpay.api;

import com.example.bankpay.domain.*;
import com.example.bankpay.repo.*;
import com.example.bankpay.service.SagaOrchestrator;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
public class TransferController {
    private final SagaOrchestrator orchestrator;
    private final SagaRepository sagas;
    private final AccountRepository accounts;
    public TransferController(SagaOrchestrator orchestrator,SagaRepository sagas,AccountRepository accounts) {
        this.orchestrator=orchestrator; this.sagas=sagas; this.accounts=accounts;
    }
    @PostMapping("/transfers")
    public ResponseEntity<?> transfer(@RequestHeader("Idempotency-Key") String key,
                                      @Valid @RequestBody TransferRequest request) {
        var saga=orchestrator.start(key,request.fromAccount(),request.toAccount(),request.amount());
        return ResponseEntity.accepted().body(Map.of("sagaId",saga.getSagaId(),"status",saga.getStatus()));
    }
    @GetMapping("/sagas/{id}")
    public ResponseEntity<?> status(@PathVariable UUID id) {
        return sagas.findById(id).<ResponseEntity<?>>map(s -> ResponseEntity.ok(Map.of(
            "sagaId",s.getSagaId(),"status",s.getStatus(),"lastError",Objects.toString(s.getLastError(),""),
            "createdAt",s.getCreatedAt(),"updatedAt",s.getUpdatedAt())))
            .orElseGet(()->ResponseEntity.notFound().build());
    }
    @GetMapping("/accounts")
    public List<Map<String,Object>> accounts() {
        return accounts.findAll().stream().map(a->Map.<String,Object>of(
            "accountId",a.getAccountId(),"balance",a.getBalance(),"active",a.isActive())).toList();
    }
}

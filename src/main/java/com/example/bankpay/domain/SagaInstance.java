package com.example.bankpay.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="saga_instance", indexes=@Index(name="idx_saga_status", columnList="status"))
public class SagaInstance {
    @Id private UUID sagaId;
    @Column(nullable=false, unique=true) private String idempotencyKey;
    @Column(nullable=false) private String fromAccount;
    @Column(nullable=false) private String toAccount;
    @Column(nullable=false, precision=19, scale=2) private BigDecimal amount;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private SagaStatus status;
    private String lastError;
    @Column(nullable=false) private Instant createdAt;
    @Column(nullable=false) private Instant updatedAt;

    protected SagaInstance() {}
    public SagaInstance(UUID sagaId, String key, String from, String to, BigDecimal amount) {
        this.sagaId=sagaId; this.idempotencyKey=key; this.fromAccount=from; this.toAccount=to;
        this.amount=amount; this.status=SagaStatus.STARTED; this.createdAt=Instant.now(); this.updatedAt=createdAt;
    }
    @PreUpdate void touch(){ updatedAt=Instant.now(); }
    public UUID getSagaId(){return sagaId;} public String getIdempotencyKey(){return idempotencyKey;}
    public String getFromAccount(){return fromAccount;} public String getToAccount(){return toAccount;}
    public BigDecimal getAmount(){return amount;} public SagaStatus getStatus(){return status;}
    public String getLastError(){return lastError;} public Instant getCreatedAt(){return createdAt;}
    public Instant getUpdatedAt(){return updatedAt;}
    public void setStatus(SagaStatus s){status=s;} public void setLastError(String e){lastError=e;}
}

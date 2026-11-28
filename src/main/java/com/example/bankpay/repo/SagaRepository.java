package com.example.bankpay.repo;
import com.example.bankpay.domain.SagaInstance;
import com.example.bankpay.domain.SagaStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface SagaRepository extends JpaRepository<SagaInstance, UUID> {
    Optional<SagaInstance> findByIdempotencyKey(String key);
    List<SagaInstance> findTop100ByStatusInOrderByCreatedAtAsc(Collection<SagaStatus> statuses);
}

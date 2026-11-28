package com.example.bankpay.repo;
import com.example.bankpay.domain.ProcessedCommand;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ProcessedCommandRepository extends JpaRepository<ProcessedCommand,Long> {
    boolean existsByConsumerNameAndCommandId(String consumerName, String commandId);
}

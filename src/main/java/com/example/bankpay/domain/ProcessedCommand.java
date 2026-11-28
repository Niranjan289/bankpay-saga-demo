package com.example.bankpay.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="processed_command", uniqueConstraints=@UniqueConstraint(columnNames={"consumerName","commandId"}))
public class ProcessedCommand {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String consumerName;
    @Column(nullable=false) private String commandId;
    @Column(nullable=false) private Instant processedAt=Instant.now();
    protected ProcessedCommand(){}
    public ProcessedCommand(String consumer, String command){consumerName=consumer;commandId=command;}
}

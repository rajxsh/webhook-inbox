package io.webhookinbox.server.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Data
@Entity
@Table(name = "replay_attempts")
public class ReplayAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID eventId;

    @Column(nullable = false)
    private String targetUrl;

    private Integer statusCode;

    @Column(columnDefinition = "TEXT")
    private String error;

    private Long durationMs;

    @CreationTimestamp
    private Instant attemptedAt;
}

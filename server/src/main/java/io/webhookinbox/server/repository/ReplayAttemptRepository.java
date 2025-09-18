package io.webhookinbox.server.repository;

import io.webhookinbox.server.model.ReplayAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;
@Repository
public interface ReplayAttemptRepository extends JpaRepository<ReplayAttempt, UUID> {

}

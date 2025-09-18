package io.webhookinbox.server.repository;

import io.webhookinbox.server.model.Inbox;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;
@Repository
public interface InboxRepository extends JpaRepository<Inbox, UUID> {
    Optional<Inbox>findBySlug(String slug);
}

package io.webhookinbox.server.repository;

import io.webhookinbox.server.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;
@Repository
public interface EventRepository extends JpaRepository<Event, UUID> {
    List<Event> findByInboxIdOrderByReceivedAtDesc(UUID inboxID);
}

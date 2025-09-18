package io.webhookinbox.server.service;

import io.webhookinbox.server.model.Inbox;
import io.webhookinbox.server.repository.InboxRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class InboxService {

    private final InboxRepository inboxRepository;

    @Autowired
    public InboxService(InboxRepository inboxRepository){
        this.inboxRepository=inboxRepository;
    }

    public Inbox createInbox(String name)
    {
        Inbox newInbox = new Inbox();
        newInbox.setName(name);

        String slug = UUID.randomUUID().toString();
        newInbox.setSlug(slug);
        return inboxRepository.save(newInbox);
    }
}

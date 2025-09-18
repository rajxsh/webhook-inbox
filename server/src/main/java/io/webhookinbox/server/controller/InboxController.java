package io.webhookinbox.server.controller;

import io.webhookinbox.server.dto.CreateInboxRequest;
import io.webhookinbox.server.dto.CreateInboxResponse;
import io.webhookinbox.server.model.Inbox;
import io.webhookinbox.server.service.InboxService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inboxes")
@RequiredArgsConstructor
public class InboxController {
    private final InboxService inboxService;

    @PostMapping
    public ResponseEntity<CreateInboxResponse> createInbox(
            @RequestBody(required = false) CreateInboxRequest body,
            HttpServletRequest req) {

        String name = body != null ? body.getName() : null;
        Inbox inbox = inboxService.createInbox(name);

        // Prefer forwarded headers if present (ngrok/reverse proxy)
        String proto = headerOr(req, "X-Forwarded-Proto", req.getScheme());
        String host  = headerOr(req, "X-Forwarded-Host",
                req.getServerName() + ":" + req.getServerPort());

        String url = String.format("%s://%s/in/%s", proto, host, inbox.getSlug());
        return ResponseEntity.ok(new CreateInboxResponse(inbox.getSlug(), url));
    }

    private static String headerOr(HttpServletRequest r, String h, String fallback) {
        String v = r.getHeader(h);
        return (v == null || v.isBlank()) ? fallback : v;
    }
}

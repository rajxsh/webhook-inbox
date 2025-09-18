package io.webhookinbox.server.controller;

import io.webhookinbox.server.model.Event;
import io.webhookinbox.server.service.EventService;
import io.webhookinbox.server.service.SseService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class WebhookController {
    private final EventService eventService;
    private final SseService sseService;

    // Public ingest: ANY method to /in/{slug}
    @RequestMapping(value = "/in/{slug}/**")
    public String ingest(@PathVariable String slug, HttpServletRequest request) {
        Event saved = eventService.createEvent(slug, request);
        sseService.push(slug, saved);
        return "ok";
    }

    // List events (admin)
    @GetMapping("/api/inboxes/{slug}/events")
    public List<Event> list(@PathVariable String slug,
                            @RequestParam(defaultValue = "50") int limit) {
        return eventService.listLatest(slug, Math.min(limit, 200));
    }

    // SSE stream (admin)
    @GetMapping(path = "/api/inboxes/{slug}/events/stream",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@PathVariable String slug) {
        return sseService.subscribe(slug);
    }
}

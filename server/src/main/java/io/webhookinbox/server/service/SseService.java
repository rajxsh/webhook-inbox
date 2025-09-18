package io.webhookinbox.server.service;

import io.webhookinbox.server.model.Event;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

@Service
public class SseService {
    private final Map<String, CopyOnWriteArrayList<SseEmitter>> streams = new ConcurrentHashMap<>();

    public SseEmitter subscribe(String slug) {
        SseEmitter emitter = new SseEmitter(0L); // no server timeout
        streams.computeIfAbsent(slug, k -> new CopyOnWriteArrayList<>()).add(emitter);

        emitter.onCompletion(() -> streams.getOrDefault(slug, new CopyOnWriteArrayList<>()).remove(emitter));
        emitter.onTimeout(() -> streams.getOrDefault(slug, new CopyOnWriteArrayList<>()).remove(emitter));
        try { emitter.send(SseEmitter.event().data("connected")); } catch (IOException ignored) {}
        return emitter;
    }

    public void push(String slug, Event e) {
        List<SseEmitter> list = streams.get(slug);
        if (list == null) return;
        for (SseEmitter em : list) {
            try {
                // keep it compact; you can format JSON prettier later
                String line = String.format("{\"id\":\"%s\",\"method\":\"%s\",\"path\":\"%s\",\"at\":\"%s\"}",
                        e.getId(), e.getHttpMethod(), e.getHttpPath(), e.getReceivedAt());
                em.send(SseEmitter.event().data(line));
            } catch (IOException ioe) {
                em.complete();
            }
        }
    }
}

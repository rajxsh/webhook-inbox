package io.webhookinbox.server.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.webhookinbox.server.model.Event;
import io.webhookinbox.server.model.ReplayAttempt;
import io.webhookinbox.server.repository.EventRepository;
import io.webhookinbox.server.repository.ReplayAttemptRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReplayService {
    private final EventRepository eventRepo;
    private final ReplayAttemptRepository replayRepo;
    private final WebClient webClient;
    private final ObjectMapper om = new ObjectMapper();

    public ReplayAttempt replay(String eventIdStr, String targetUrl) {
        UUID eventId = UUID.fromString(eventIdStr);
        Event ev = eventRepo.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));

        Instant start = Instant.now();
        ReplayAttempt attempt = new ReplayAttempt();
        attempt.setEventId(ev.getId());
        attempt.setTargetUrl(targetUrl);

        try {
            var reqSpec = webClient.method(org.springframework.http.HttpMethod.valueOf(ev.getHttpMethod()))
                    .uri(targetUrl);

            // copy headers if you want (parse JSON map); simple MVP skips.
            if (ev.getBody() != null && !ev.getBody().isBlank()) {
                reqSpec.body(BodyInserters.fromValue(ev.getBody()));
            }

            var res = reqSpec.exchangeToMono(r -> r.toEntity(String.class)).block(Duration.ofSeconds(6));
            attempt.setStatusCode(Optional.ofNullable(res).map(r -> r.getStatusCode().value()).orElse(null));
            attempt.setError(null);
        } catch (Exception ex) {
            attempt.setError(ex.getClass().getSimpleName() + ": " + ex.getMessage());
        } finally {
            long dur = Duration.between(start, Instant.now()).toMillis();
            attempt.setDurationMs(dur);
        }

        return replayRepo.save(attempt);
    }
}

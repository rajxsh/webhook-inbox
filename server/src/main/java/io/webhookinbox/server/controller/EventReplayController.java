package io.webhookinbox.server.controller;

import io.webhookinbox.server.dto.ReplayRequest;
import io.webhookinbox.server.model.ReplayAttempt;
import io.webhookinbox.server.service.ReplayService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventReplayController {
    private final ReplayService replayService;

    @PostMapping("/{id}/replay")
    public ResponseEntity<ReplayAttempt> replay(@PathVariable String id,
                                                @RequestBody ReplayRequest req) {
        return ResponseEntity.ok(replayService.replay(id, req.getTargetUrl()));
    }
}

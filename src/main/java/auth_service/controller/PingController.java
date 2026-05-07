package auth_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
public class PingController {

    private final long startTime = System.currentTimeMillis();

    @GetMapping("/ping")
    public ResponseEntity<Map<String, Object>> ping() {
        return ResponseEntity.ok(Map.of(
            "status",    "ok",
            "timestamp", Instant.now().toString(),
            "uptime_ms", System.currentTimeMillis() - startTime
        ));
    }
}


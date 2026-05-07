package auth_service.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

@Component("mongodb")  // overrides Spring's default mongo check
public class MongoHealthIndicator implements HealthIndicator {

    private final MongoTemplate mongoTemplate;

    public MongoHealthIndicator(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public Health health() {
        long start = System.currentTimeMillis();
        try {
            mongoTemplate.getDb().runCommand(
                new org.bson.Document("ping", 1)
            );
            long latency = System.currentTimeMillis() - start;

            // degraded if slow
            if (latency > 200) {
                return Health.status("DEGRADED")
                    .withDetail("latency_ms", latency)
                    .build();
            }

            return Health.up()
                .withDetail("latency_ms", latency)
                .build();

        } catch (Exception e) {
            long latency = System.currentTimeMillis() - start;
            return Health.down()
                .withDetail("latency_ms", latency)
                .withDetail("error", e.getMessage())
                .build();
        }
    }
}


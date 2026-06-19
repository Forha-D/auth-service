package auth_service.health;

import org.springframework.boot.actuate.health.SimpleStatusAggregator;
//import org.springframework.boot.actuate.health.Status;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HealthConfig {

    @Bean
    public SimpleStatusAggregator customStatusAggregator() {
        // priority order — first match wins
        return new SimpleStatusAggregator(
            "DOWN",      // → 503
            "DEGRADED",  // → 200 but warns
            "UP"         // → 200 all good
        );
    }
}

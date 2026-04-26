package auth_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
// import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import auth_service.security.JwtAuthFilter;

@Configuration
public class SecurityConfig {
    
    @Bean
    public JwtAuthFilter jwtAuthFilter() {
        return new JwtAuthFilter();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            // .sessionManagement(session -> 
            //     session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            // )

            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/auth/**").permitAll()
                
                //USER endpoints
                .requestMatchers("/user/**").hasAnyRole("USER", "ADMIN")

                 //ADMIN endpoints
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
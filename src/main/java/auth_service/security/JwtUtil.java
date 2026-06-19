package auth_service.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.List;

import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

  // private static final String SECRET_KEY = "mysecretkeymysecretkeymysecretkey12"; // 32 chars for HS256
  
   @Value("${jwt.secret}")
   private String secretKey;
    
    private static final long ACCESS_TOKEN_VALIDITY = 86400000; // 1 day in milliseconds
    private static final long REFRESH_TOKEN_VALIDITY = 604800000; // 7 days in milliseconds


    public String generateAccessToken(String email, List<String> roles) {
    SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    return Jwts.builder()
            .setIssuer("auth-service") 
            .setSubject(email)
            .claim("roles", roles) // Add roles as a claim
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + ACCESS_TOKEN_VALIDITY))
            .signWith(key, SignatureAlgorithm.HS256)
            .compact();
}

    public String generateRefreshToken(String email) {
        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .setIssuer("auth-service") 
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + REFRESH_TOKEN_VALIDITY))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims getClaimsFromToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

}

package com.hms.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;

@Component
public class TokenFilter extends AbstractGatewayFilterFactory<TokenFilter.Config> {

    @Value("${jwt.secret}")
    private String secret;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    public TokenFilter(){
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange,chain)->{
            if (exchange.getRequest().getMethod() == HttpMethod.OPTIONS) {
                return chain.filter(exchange);
            }
          String path=exchange.getRequest().getPath().toString();
          if (path.equals("/user/login") || path.equals("/user/register")){
              return chain.filter(exchange.mutate().request(r->r.header("X-Secret-Key","SECRET")).build());
          }
            HttpHeaders headers=exchange.getRequest().getHeaders();
          if (!headers.containsHeader(HttpHeaders.AUTHORIZATION)){
              throw new RuntimeException("Authorization header is missing");
          }
          String authHeader=headers.getFirst(HttpHeaders.AUTHORIZATION);
          if (authHeader==null || !authHeader.startsWith("Bearer")){
              throw new RuntimeException("Authorization header is invalid");
          }
          String token=authHeader.substring(7);
          try {
              Claims claims= Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token).getPayload();
                exchange=exchange.mutate().request(r->r.header("X-Secret-Key","SECRET")).build();
          } catch (RuntimeException e) {
              throw new RuntimeException("Token is Invalid");
          }
          return chain.filter(exchange);
        };
    }

    public static class Config{

    }
}

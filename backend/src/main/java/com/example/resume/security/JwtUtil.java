package com.example.resume.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {
   @Generated
   private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);
   @Value("${app.jwt.secret}")
   private String secret;
   @Value("${app.jwt.expire}")
   private long expire;
   @Value("${app.jwt.share-expire}")
   private long shareExpire;
   private SecretKey key;

   @PostConstruct
   public void init() {
      this.key = Keys.hmacShaKeyFor(this.secret.getBytes(StandardCharsets.UTF_8));
   }

   public String generateToken(Long userId, String username) {
      Date now = new Date();
      Date expiry = new Date(now.getTime() + this.expire);
      return Jwts.builder().subject(username).claim("userId", userId).issuedAt(now).expiration(expiry).signWith(this.key).compact();
   }

   public String generateShareToken(Long linkId, Long versionId) {
      Date now = new Date();
      Date expiry = new Date(now.getTime() + this.shareExpire);
      JwtBuilder builder = Jwts.builder()
         .subject("share-" + linkId)
         .claim("kind", "share")
         .claim("linkId", linkId)
         .issuedAt(now)
         .expiration(expiry)
         .signWith(this.key);
      if (versionId != null) {
         builder.claim("versionId", versionId);
      }

      return builder.compact();
   }

   public Claims parse(String token) {
      try {
         return (Claims)Jwts.parser().verifyWith(this.key).build().parseSignedClaims(token).getPayload();
      } catch (Exception var3) {
         log.debug("JWT 解析失败: {}", var3.getMessage());
         return null;
      }
   }
}

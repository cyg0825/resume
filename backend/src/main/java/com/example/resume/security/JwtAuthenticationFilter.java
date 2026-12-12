package com.example.resume.security;

import com.example.resume.entity.ShareLink;
import com.example.resume.mapper.ShareLinkMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Generated;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
   private final JwtUtil jwtUtil;
   private final ShareLinkMapper shareLinkMapper;

   protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
      String header = request.getHeader("Authorization");
      if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
         String token = header.substring(7);
         Claims claims = this.jwtUtil.parse(token);
         if (claims != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            if ("share".equals(claims.get("kind")) && !this.isLinkStillValid(claims)) {
               filterChain.doFilter(request, response);
               return;
            }

            String username = claims.getSubject();
            boolean visitor = "share".equals(claims.get("kind"));
            String role = visitor ? "ROLE_VISITOR" : "ROLE_ADMIN";
            Object principal = username;
            if (visitor) {
               Long boundVersionId = claims.get("versionId") instanceof Number n ? n.longValue() : null;
               Long linkId = claims.get("linkId") instanceof Number nx ? nx.longValue() : null;
               principal = new SharePrincipal(linkId, boundVersionId);
            }

            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
               principal, null, List.of(new SimpleGrantedAuthority(role))
            );
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
         }
      }

      filterChain.doFilter(request, response);
   }

   private boolean isLinkStillValid(Claims claims) {
      try {
         Object linkIdObj = claims.get("linkId");
         if (linkIdObj == null) {
            return false;
         } else {
            ShareLink link = (ShareLink)this.shareLinkMapper.selectById(((Number)linkIdObj).longValue());
            return link != null
               && Integer.valueOf(1).equals(link.getEnabled())
               && (link.getExpireTime() == null || link.getExpireTime().isAfter(LocalDateTime.now()));
         }
      } catch (Exception var4) {
         return false;
      }
   }

   @Generated
   public JwtAuthenticationFilter(final JwtUtil jwtUtil, final ShareLinkMapper shareLinkMapper) {
      this.jwtUtil = jwtUtil;
      this.shareLinkMapper = shareLinkMapper;
   }
}

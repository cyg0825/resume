package com.example.resume.util;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;

public final class IpUtils {
   private IpUtils() {
   }

   public static String getClientIp(HttpServletRequest request) {
      String[] headers = new String[]{"X-Forwarded-For", "X-Real-IP", "Proxy-Client-IP", "WL-Proxy-Client-IP", "HTTP_CLIENT_IP", "HTTP_X_FORWARDED_FOR"};

      for (String header : headers) {
         String ip = request.getHeader(header);
         if (StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip)) {
            int comma = ip.indexOf(44);
            String candidate = (comma >= 0 ? ip.substring(0, comma) : ip).trim();
            if (StringUtils.hasText(candidate) && !"unknown".equalsIgnoreCase(candidate)) {
               return candidate;
            }
         }
      }

      return request.getRemoteAddr();
   }
}

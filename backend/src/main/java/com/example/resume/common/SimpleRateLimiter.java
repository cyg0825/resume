package com.example.resume.common;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class SimpleRateLimiter {
   private static final int DEFAULT_LIMIT = 20;
   private static final long WINDOW_MS = 60000L;
   private final Map<String, Deque<Long>> records = new ConcurrentHashMap<>();

   public boolean allow(String key) {
      return this.allow(key, 20);
   }

   public boolean allow(String key, int limit) {
      long now = System.currentTimeMillis();
      Deque<Long> deque = this.records.computeIfAbsent(key, k -> new ArrayDeque<>());
      synchronized (deque) {
         while (!deque.isEmpty() && now - deque.peekFirst() > 60000L) {
            deque.pollFirst();
         }

         if (deque.size() >= limit) {
            return false;
         } else {
            deque.addLast(now);
            return true;
         }
      }
   }
}

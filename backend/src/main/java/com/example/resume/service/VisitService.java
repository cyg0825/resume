package com.example.resume.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.resume.entity.VisitLog;
import com.example.resume.mapper.VisitLogMapper;
import java.net.URI;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import lombok.Generated;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class VisitService {
   private final VisitLogMapper visitLogMapper;
   @Value("${app.visit.session-window-minutes:30}")
   private long sessionWindowMinutes;

   public boolean record(String ip, String userAgent, String referer, String path, String sessionId) {
      LocalDateTime since = LocalDateTime.now().minusMinutes(this.sessionWindowMinutes);
      long recent = StringUtils.hasText(sessionId)
         ? this.visitLogMapper.countRecentBySession(sessionId, since)
         : this.visitLogMapper.countRecentByIp(ip, since);
      if (recent > 0L) {
         return false;
      } else {
         VisitLog log = new VisitLog();
         log.setIp(ip);
         log.setUserAgent(this.truncate(userAgent, 500));
         log.setReferer(this.truncate(referer, 500));
         log.setPath(this.truncate(path, 255));
         log.setSessionId(this.truncate(sessionId, 64));
         this.visitLogMapper.insert(log);
         return true;
      }
   }

   public Map<String, Object> overview() {
      LocalDateTime todayStart = LocalDate.now().atStartOfDay();
      Map<String, Object> data = new LinkedHashMap<>();
      data.put("totalVisits", this.visitLogMapper.selectCount(null));
      data.put("uniqueVisitors", this.visitLogMapper.countDistinctIp());
      data.put("todayVisits", this.visitLogMapper.selectCount((Wrapper)new LambdaQueryWrapper<VisitLog>().ge(VisitLog::getVisitTime, todayStart)));
      data.put("todayUniqueVisitors", this.visitLogMapper.countDistinctIpSince(todayStart));
      data.put("sessionWindowMinutes", this.sessionWindowMinutes);
      return data;
   }

   public List<Map<String, Object>> trend(int days) {
      LocalDate today = LocalDate.now();
      LocalDateTime since = today.minusDays((long)days - 1L).atStartOfDay();
      List<Map<String, Object>> rows = this.visitLogMapper.dailyTrend(since);
      Map<LocalDate, Map<String, Object>> rowMap = new LinkedHashMap<>();

      for (Map<String, Object> row : rows) {
         LocalDate date = this.toLocalDate(row.get("d"));
         rowMap.put(date, row);
      }

      List<Map<String, Object>> result = new ArrayList<>();

      for (int i = 0; i < days; i++) {
         LocalDate date = today.minusDays((long)days - 1L - (long)i);
         Map<String, Object> row = rowMap.get(date);
         Map<String, Object> item = new LinkedHashMap<>();
         item.put("date", date.toString());
         item.put("visits", row != null ? ((Number)row.get("c")).longValue() : 0L);
         item.put("uniqueVisitors", row != null ? ((Number)row.get("u")).longValue() : 0L);
         result.add(item);
      }

      return result;
   }

   public List<Map<String, Object>> sources() {
      List<Map<String, Object>> rows = this.visitLogMapper.countByReferer();
      Map<String, Long> hostCount = new LinkedHashMap<>();

      for (Map<String, Object> row : rows) {
         String src = String.valueOf(row.get("src"));
         long count = ((Number)row.get("c")).longValue();
         String host = "直接访问".equals(src) ? "直接访问" : this.extractHost(src);
         hostCount.merge(host, count, Long::sum);
      }

      return hostCount.entrySet().stream().map(e -> {
         Map<String, Object> m = new LinkedHashMap<>();
         m.put("source", e.getKey());
         m.put("count", e.getValue());
         return m;
      }).sorted((a, b) -> Long.compare((Long)b.get("count"), (Long)a.get("count"))).collect(Collectors.toList());
   }

   public List<Map<String, Object>> topIps(int days) {
      LocalDateTime since = LocalDate.now().minusDays((long)days - 1L).atStartOfDay();
      List<Map<String, Object>> rows = this.visitLogMapper.topIps(since, 10);
      List<Map<String, Object>> result = new ArrayList<>();

      for (Map<String, Object> row : rows) {
         Map<String, Object> item = new LinkedHashMap<>();
         item.put("ip", String.valueOf(row.get("ip")));
         item.put("count", ((Number)row.get("c")).longValue());
         result.add(item);
      }

      return result;
   }

   private String extractHost(String url) {
      try {
         URI uri = URI.create(url);
         String host = uri.getHost();
         return StringUtils.hasText(host) ? host : url;
      } catch (Exception var4) {
         return url;
      }
   }

   private LocalDate toLocalDate(Object value) {
      if (value instanceof LocalDate) {
         return (LocalDate)value;
      } else if (value instanceof Date d) {
         return d.toLocalDate();
      } else {
         return value instanceof java.util.Date d ? d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate() : LocalDate.parse(String.valueOf(value));
      }
   }

   private String truncate(String value, int maxLength) {
      if (value == null) {
         return null;
      } else {
         return value.length() > maxLength ? value.substring(0, maxLength) : value;
      }
   }

   @Generated
   public VisitService(final VisitLogMapper visitLogMapper) {
      this.visitLogMapper = visitLogMapper;
   }
}

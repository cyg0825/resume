package com.example.resume.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.resume.entity.VisitLog;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface VisitLogMapper extends BaseMapper<VisitLog> {
   @Select({"SELECT COUNT(DISTINCT ip) FROM visit_log"})
   long countDistinctIp();

   @Select({"SELECT COUNT(*) FROM visit_log WHERE session_id = #{sessionId} AND visit_time >= #{since}"})
   long countRecentBySession(@Param("sessionId") String sessionId, @Param("since") LocalDateTime since);

   @Select({"SELECT COUNT(*) FROM visit_log WHERE ip = #{ip} AND visit_time >= #{since}"})
   long countRecentByIp(@Param("ip") String ip, @Param("since") LocalDateTime since);

   @Select({"SELECT COUNT(DISTINCT ip) FROM visit_log WHERE visit_time >= #{since}"})
   long countDistinctIpSince(@Param("since") LocalDateTime since);

   @Select({"SELECT DATE(visit_time) AS d,\n       COUNT(*) AS c,\n       COUNT(DISTINCT ip) AS u\nFROM visit_log\nWHERE visit_time >= #{since}\nGROUP BY DATE(visit_time)\nORDER BY d\n"})
   List<Map<String, Object>> dailyTrend(@Param("since") LocalDateTime since);

   @Select({"SELECT COALESCE(NULLIF(TRIM(referer), ''), '直接访问') AS src,\n       COUNT(*) AS c\nFROM visit_log\nGROUP BY src\nORDER BY c DESC\nLIMIT 20\n"})
   List<Map<String, Object>> countByReferer();

   @Select({"SELECT ip, COUNT(*) AS c\nFROM visit_log\nWHERE visit_time >= #{since}\nGROUP BY ip\nORDER BY c DESC\nLIMIT #{limit}\n"})
   List<Map<String, Object>> topIps(@Param("since") LocalDateTime since, @Param("limit") int limit);
}

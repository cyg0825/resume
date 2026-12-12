package com.example.resume.controller;

import com.example.resume.common.Result;
import com.example.resume.service.VisitService;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/admin/stats"})
public class StatsController {
   private final VisitService visitService;

   @GetMapping({"/overview"})
   public Result<Map<String, Object>> overview() {
      return Result.success(this.visitService.overview());
   }

   @GetMapping({"/trend"})
   public Result<List<Map<String, Object>>> trend(@RequestParam(defaultValue = "7") int days) {
      int safeDays = Math.min(Math.max(days, 1), 90);
      return Result.success(this.visitService.trend(safeDays));
   }

   @GetMapping({"/sources"})
   public Result<List<Map<String, Object>>> sources() {
      return Result.success(this.visitService.sources());
   }

   @GetMapping({"/top-ips"})
   public Result<List<Map<String, Object>>> topIps(@RequestParam(defaultValue = "7") int days) {
      int safeDays = Math.min(Math.max(days, 1), 90);
      return Result.success(this.visitService.topIps(safeDays));
   }

   @Generated
   public StatsController(final VisitService visitService) {
      this.visitService = visitService;
   }
}

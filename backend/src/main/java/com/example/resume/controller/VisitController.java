package com.example.resume.controller;

import com.example.resume.common.Result;
import com.example.resume.dto.VisitRequest;
import com.example.resume.service.VisitService;
import com.example.resume.util.IpUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Generated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/visit"})
public class VisitController {
   private final VisitService visitService;

   @PostMapping
   public Result<Void> record(@RequestBody(required = false) VisitRequest body, HttpServletRequest request) {
      String path = body != null ? body.getPath() : null;
      String sessionId = body != null ? body.getSessionId() : null;
      this.visitService.record(IpUtils.getClientIp(request), request.getHeader("User-Agent"), request.getHeader("Referer"), path, sessionId);
      return Result.success();
   }

   @Generated
   public VisitController(final VisitService visitService) {
      this.visitService = visitService;
   }
}

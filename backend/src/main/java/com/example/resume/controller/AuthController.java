package com.example.resume.controller;

import com.example.resume.common.Result;
import com.example.resume.dto.LoginRequest;
import com.example.resume.service.AuthService;
import com.example.resume.vo.LoginVO;
import jakarta.validation.Valid;
import lombok.Generated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/auth"})
public class AuthController {
   private final AuthService authService;

   @PostMapping({"/login"})
   public Result<LoginVO> login(@Valid @RequestBody LoginRequest request) {
      return Result.success(this.authService.login(request));
   }

   @PostMapping({"/logout"})
   public Result<Void> logout() {
      return Result.success();
   }

   @Generated
   public AuthController(final AuthService authService) {
      this.authService = authService;
   }
}

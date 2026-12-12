package com.example.resume.controller;

import com.example.resume.common.Result;
import com.example.resume.dto.PasswordChangeRequest;
import com.example.resume.service.AuthService;
import jakarta.validation.Valid;
import lombok.Generated;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/admin/account"})
public class AccountController {
   private final AuthService authService;

   @PutMapping({"/password"})
   public Result<Void> changePassword(Authentication authentication, @Valid @RequestBody PasswordChangeRequest request) {
      this.authService.changePassword(authentication.getName(), request);
      return Result.success();
   }

   @Generated
   public AccountController(final AuthService authService) {
      this.authService = authService;
   }
}

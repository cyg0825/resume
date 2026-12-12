package com.example.resume.controller;

import com.example.resume.common.Result;
import com.example.resume.service.OwnerService;
import java.util.List;
import lombok.Generated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/admin/owners"})
public class OwnerController {
   private final OwnerService ownerService;

   @GetMapping
   public Result<List<String>> list() {
      return Result.success(this.ownerService.listOwners());
   }

   @Generated
   public OwnerController(final OwnerService ownerService) {
      this.ownerService = ownerService;
   }
}
